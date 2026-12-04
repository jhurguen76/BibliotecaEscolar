package Datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import Logica.Multa;
import Logica.MultaEstandar;
import Logica.MultaExonerada;

public class daoMulta {

	public List<Multa> listarTodas() throws SQLException {
		List<Multa> lista = new ArrayList<>();
		String sql = "SELECT id_multa, dias_retraso, monto_total, pagada, tipo_calculo, detalle_calculo FROM multas ORDER BY id_multa DESC";
		dConexion conexion = new dConexion();
		try (Connection c = conexion.conectar();
				PreparedStatement ps = c.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				lista.add(mapearMulta(rs));
			}
		}
		return lista;
	}

	public List<String[]> listarResumenConSocio() throws SQLException {
		List<String[]> filas = new ArrayList<>();
		String sql = "SELECT m.id_multa, p.id_prestamo, s.nombre_completo, s.ci, d.fecha_entrega_real, "
				+ "m.dias_retraso, m.tipo_calculo, m.detalle_calculo, m.monto_total, m.pagada "
				+ "FROM multas m "
				+ "INNER JOIN devoluciones d ON m.id_devolucion = d.id_devolucion "
				+ "INNER JOIN prestamos p ON d.id_prestamo = p.id_prestamo "
				+ "INNER JOIN socios s ON p.id_socio = s.id_socio "
				+ "ORDER BY m.pagada ASC, m.id_multa DESC";
		dConexion conexion = new dConexion();
		try (Connection c = conexion.conectar();
				PreparedStatement ps = c.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				String[] fila = new String[] {
						String.valueOf(rs.getInt("id_multa")),
						String.valueOf(rs.getInt("id_prestamo")),
						rs.getString("nombre_completo"),
						rs.getString("ci"),
						rs.getDate("fecha_entrega_real").toString(),
						String.valueOf(rs.getInt("dias_retraso")),
						rs.getString("tipo_calculo"),
						rs.getString("detalle_calculo") != null ? rs.getString("detalle_calculo") : "",
						String.format("Bs. %.2f", rs.getDouble("monto_total")),
						rs.getBoolean("pagada") ? "PAGADA" : "PENDIENTE"
				};
				filas.add(fila);
			}
		}
		return filas;
	}

	public Multa buscarPorId(int idMulta) throws SQLException {
		String sql = "SELECT id_multa, dias_retraso, monto_total, pagada, tipo_calculo, detalle_calculo FROM multas WHERE id_multa = ?";
		dConexion conexion = new dConexion();
		try (Connection c = conexion.conectar();
				PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idMulta);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapearMulta(rs);
				}
			}
		}
		return null;
	}

	public boolean marcarComoPagada(int idMulta) throws SQLException {
		String sql = "UPDATE multas SET pagada = 1 WHERE id_multa = ?";
		dConexion conexion = new dConexion();
		try (Connection c = conexion.conectar();
				PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idMulta);
			return ps.executeUpdate() > 0;
		}
	}

	public static Multa mapearMulta(ResultSet rs) throws SQLException {
		Multa m = new Multa(
				rs.getInt("id_multa"),
				rs.getInt("dias_retraso"),
				rs.getDouble("monto_total"),
				rs.getBoolean("pagada"));
		String tipo = rs.getString("tipo_calculo");
		String detalle = rs.getString("detalle_calculo");
		if ("EXONERADA".equalsIgnoreCase(tipo)) {
			String motivo = (detalle != null && !detalle.trim().isEmpty()) ? detalle : "Exoneración autorizada";
			m.setEstrategiaCalculo(new MultaExonerada(motivo));
		} else {
			double tarifa = (m.getDiasRetraso() > 0) ? (m.getMontoTotal() / m.getDiasRetraso()) : 2.0;
			m.setEstrategiaCalculo(new MultaEstandar(Math.round(tarifa * 100.0) / 100.0));
		}
		return m;
	}
}
