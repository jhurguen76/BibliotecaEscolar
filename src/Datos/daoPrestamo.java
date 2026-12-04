package Datos;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import Logica.DetallePrestamo;
import Logica.Devolucion;
import Logica.Libro;
import Logica.Multa;
import Logica.Prestamo;
import Logica.Socio;

public class daoPrestamo {

	public int contarPrestamosActivosPorSocio(int idSocio) throws SQLException {
		String sql = "SELECT COUNT(*) AS total FROM prestamos WHERE id_socio = ? AND estado = 'ACTIVO'";
		dConexion conexion = new dConexion();
		try (Connection c = conexion.conectar();
				PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idSocio);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getInt("total");
				}
			}
		}
		return 0;
	}

	public void insertarConTransaccion(Prestamo prestamo) throws SQLException {
		String sqlPrestamo = "INSERT INTO prestamos (id_socio, fecha_prestamo, fecha_devolucion_prevista, estado) VALUES (?, ?, ?, ?)";
		String sqlDetalle = "INSERT INTO detalle_prestamo (id_prestamo, id_libro, cantidad) VALUES (?, ?, ?)";
		String sqlStock = "UPDATE libros SET stock_disponible = stock_disponible - ? WHERE id_libro = ? AND stock_disponible >= ?";

		dConexion conexion = new dConexion();
		Connection c = null;
		try {
			c = conexion.conectar();
			c.setAutoCommit(false);

			try (PreparedStatement psPrest = c.prepareStatement(sqlPrestamo, Statement.RETURN_GENERATED_KEYS)) {
				psPrest.setInt(1, prestamo.getSocio().getIdSocio());
				psPrest.setDate(2, Date.valueOf(prestamo.getFechaPrestamo()));
				psPrest.setDate(3, Date.valueOf(prestamo.getFechaDevolucionPrevista()));
				psPrest.setString(4, prestamo.getEstado());
				psPrest.executeUpdate();

				try (ResultSet keys = psPrest.getGeneratedKeys()) {
					if (keys.next()) {
						prestamo.setIdPrestamo(keys.getInt(1));
					} else {
						throw new SQLException("No se pudo obtener el ID generado del préstamo.");
					}
				}
			}

			try (PreparedStatement psDet = c.prepareStatement(sqlDetalle, Statement.RETURN_GENERATED_KEYS);
					PreparedStatement psStock = c.prepareStatement(sqlStock)) {
				for (DetallePrestamo det : prestamo.getDetalles()) {
					psStock.setInt(1, det.getCantidad());
					psStock.setInt(2, det.getLibro().getIdLibro());
					psStock.setInt(3, det.getCantidad());
					int actualizado = psStock.executeUpdate();
					if (actualizado == 0) {
						throw new SQLException("Stock insuficiente al confirmar el libro: " + det.getLibro().getTitulo());
					}

					psDet.setInt(1, prestamo.getIdPrestamo());
					psDet.setInt(2, det.getLibro().getIdLibro());
					psDet.setInt(3, det.getCantidad());
					psDet.executeUpdate();

					try (ResultSet detKeys = psDet.getGeneratedKeys()) {
						if (detKeys.next()) {
							det.setIdDetalle(detKeys.getInt(1));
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
					System.err.println("Error al hacer rollback: " + rbEx.getMessage());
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

	public List<Prestamo> listarTodos() throws SQLException {
		List<Prestamo> lista = new ArrayList<>();
		String sql = "SELECT p.id_prestamo, p.fecha_prestamo, p.fecha_devolucion_prevista, p.estado, "
				+ "s.id_socio, s.ci, s.nombre_completo, s.telefono, s.estado_activo, s.tipo_socio, "
				+ "s.rude, s.curso, s.paralelo, s.item, s.especialidad "
				+ "FROM prestamos p INNER JOIN socios s ON p.id_socio = s.id_socio "
				+ "ORDER BY p.id_prestamo DESC";

		dConexion conexion = new dConexion();
		try (Connection c = conexion.conectar();
				PreparedStatement ps = c.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				Socio socio = daoSocio.mapearSocio(rs);
				Prestamo p = new Prestamo(
						rs.getInt("id_prestamo"),
						rs.getDate("fecha_prestamo").toLocalDate(),
						rs.getDate("fecha_devolucion_prevista").toLocalDate(),
						rs.getString("estado"),
						socio);
				p.setDetalles(cargarDetalles(c, p.getIdPrestamo()));
				p.setDevolucion(cargarDevolucion(c, p.getIdPrestamo()));
				lista.add(p);
			}
		}
		return lista;
	}

	private List<DetallePrestamo> cargarDetalles(Connection c, int idPrestamo) throws SQLException {
		List<DetallePrestamo> detalles = new ArrayList<>();
		String sql = "SELECT dp.id_detalle, dp.cantidad, l.id_libro, l.isbn, l.titulo, l.autor, l.categoria, l.stock_disponible "
				+ "FROM detalle_prestamo dp INNER JOIN libros l ON dp.id_libro = l.id_libro "
				+ "WHERE dp.id_prestamo = ?";
		try (PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idPrestamo);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					Libro lib = new Libro(
							rs.getInt("id_libro"),
							rs.getString("isbn"),
							rs.getString("titulo"),
							rs.getString("autor"),
							rs.getString("categoria"),
							rs.getInt("stock_disponible"));
					detalles.add(new DetallePrestamo(rs.getInt("id_detalle"), rs.getInt("cantidad"), lib));
				}
			}
		}
		return detalles;
	}

	private Devolucion cargarDevolucion(Connection c, int idPrestamo) throws SQLException {
		String sql = "SELECT d.id_devolucion, d.fecha_entrega_real, d.observaciones, "
				+ "m.id_multa, m.dias_retraso, m.monto_total, m.pagada, m.tipo_calculo, m.detalle_calculo "
				+ "FROM devoluciones d LEFT JOIN multas m ON d.id_devolucion = m.id_devolucion "
				+ "WHERE d.id_prestamo = ?";
		try (PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idPrestamo);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					Devolucion dev = new Devolucion(
							rs.getInt("id_devolucion"),
							rs.getDate("fecha_entrega_real").toLocalDate(),
							rs.getString("observaciones"));
					if (rs.getObject("id_multa") != null) {
						Multa m = daoMulta.mapearMulta(rs);
						dev.setMulta(m);
					}
					return dev;
				}
			}
		}
		return null;
	}
}
