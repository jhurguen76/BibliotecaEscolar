package Datos;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import Logica.DetallePrestamo;
import Logica.Devolucion;
import Logica.Multa;
import Logica.MultaEstandar;
import Logica.MultaExonerada;
import Logica.Prestamo;

public class daoDevolucion {

	public void registrarDevolucionConTransaccion(Prestamo prestamo, Devolucion devolucion, Multa multa)
			throws SQLException {
		String sqlDev = "INSERT INTO devoluciones (id_prestamo, fecha_entrega_real, observaciones) VALUES (?, ?, ?)";
		String sqlUpdPrest = "UPDATE prestamos SET estado = 'DEVUELTO' WHERE id_prestamo = ? AND estado = 'ACTIVO'";
		String sqlStock = "UPDATE libros SET stock_disponible = stock_disponible + ? WHERE id_libro = ?";
		String sqlMulta = "INSERT INTO multas (id_devolucion, dias_retraso, monto_total, pagada, tipo_calculo, detalle_calculo) VALUES (?, ?, ?, ?, ?, ?)";

		dConexion conexion = new dConexion();
		Connection c = null;
		try {
			c = conexion.conectar();
			c.setAutoCommit(false);

			try (PreparedStatement psUpd = c.prepareStatement(sqlUpdPrest)) {
				psUpd.setInt(1, prestamo.getIdPrestamo());
				int filas = psUpd.executeUpdate();
				if (filas == 0) {
					throw new SQLException("El préstamo ya fue devuelto o no se encuentra activo.");
				}
			}

			try (PreparedStatement psDev = c.prepareStatement(sqlDev, Statement.RETURN_GENERATED_KEYS)) {
				psDev.setInt(1, prestamo.getIdPrestamo());
				psDev.setDate(2, Date.valueOf(devolucion.getFechaEntregaReal()));
				psDev.setString(3, devolucion.getObservaciones() != null ? devolucion.getObservaciones() : "");
				psDev.executeUpdate();

				try (ResultSet keys = psDev.getGeneratedKeys()) {
					if (keys.next()) {
						devolucion.setIdDevolucion(keys.getInt(1));
					}
				}
			}

			try (PreparedStatement psStock = c.prepareStatement(sqlStock)) {
				for (DetallePrestamo det : prestamo.getDetalles()) {
					psStock.setInt(1, det.getCantidad());
					psStock.setInt(2, det.getLibro().getIdLibro());
					psStock.executeUpdate();
				}
			}

			if (multa != null) {
				try (PreparedStatement psMulta = c.prepareStatement(sqlMulta, Statement.RETURN_GENERATED_KEYS)) {
					psMulta.setInt(1, devolucion.getIdDevolucion());
					psMulta.setInt(2, multa.getDiasRetraso());
					psMulta.setDouble(3, multa.getMontoTotal());
					psMulta.setBoolean(4, multa.isPagada());

					if (multa.getEstrategiaCalculo() instanceof MultaExonerada) {
						MultaExonerada ex = (MultaExonerada) multa.getEstrategiaCalculo();
						psMulta.setString(5, "EXONERADA");
						psMulta.setString(6, ex.getMotivoJustificacion());
					} else if (multa.getEstrategiaCalculo() instanceof MultaEstandar) {
						MultaEstandar est = (MultaEstandar) multa.getEstrategiaCalculo();
						psMulta.setString(5, "ESTANDAR");
						psMulta.setString(6, String.format("Tarifa: Bs. %.2f/día", est.getTarifaPorDia()));
					} else {
						psMulta.setString(5, "ESTANDAR");
						psMulta.setString(6, "Cálculo estándar");
					}

					psMulta.executeUpdate();
					try (ResultSet mKeys = psMulta.getGeneratedKeys()) {
						if (mKeys.next()) {
							multa.setIdMulta(mKeys.getInt(1));
						}
					}
				}
			}

			c.commit();
		} catch (SQLException ex) {
			if (c != null) {
				try {
					c.rollback();
				} catch (SQLException rbEx) {
					System.err.println("Error en rollback de devolución: " + rbEx.getMessage());
				}
			}
			throw ex;
		} finally {
			if (c != null) {
				try {
					c.setAutoCommit(true);
				} catch (SQLException ignored) {
				}
				conexion.desconectar(c);
			}
		}
	}
}
