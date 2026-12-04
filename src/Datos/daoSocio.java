package Datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import Logica.Docente;
import Logica.Estudiante;
import Logica.Socio;

public class daoSocio {

	public boolean insertar(Socio socio) throws SQLException {
		String sql = "INSERT INTO socios (ci, nombre_completo, telefono, estado_activo, tipo_socio, rude, curso, paralelo, item, especialidad) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
		dConexion conexion = new dConexion();
		try (Connection c = conexion.conectar();
				PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, socio.getCi().trim());
			ps.setString(2, socio.getNombreCompleto().trim());
			ps.setString(3, socio.getTelefono() != null ? socio.getTelefono().trim() : "");
			ps.setBoolean(4, socio.isEstadoActivo());

			if (socio instanceof Estudiante) {
				Estudiante est = (Estudiante) socio;
				ps.setString(5, "ESTUDIANTE");
				ps.setString(6, est.getRude().trim());
				ps.setString(7, est.getCurso().trim());
				ps.setString(8, est.getParalelo().trim());
				ps.setNull(9, Types.VARCHAR);
				ps.setNull(10, Types.VARCHAR);
			} else if (socio instanceof Docente) {
				Docente doc = (Docente) socio;
				ps.setString(5, "DOCENTE");
				ps.setNull(6, Types.VARCHAR);
				ps.setNull(7, Types.VARCHAR);
				ps.setNull(8, Types.VARCHAR);
				ps.setString(9, doc.getItem().trim());
				ps.setString(10, doc.getEspecialidad().trim());
			} else {
				throw new SQLException("Tipo de socio no soportado.");
			}

			int filas = ps.executeUpdate();
			if (filas > 0) {
				try (ResultSet keys = ps.getGeneratedKeys()) {
					if (keys.next()) {
						socio.setIdSocio(keys.getInt(1));
					}
				}
				return true;
			}
			return false;
		}
	}

	public boolean actualizar(Socio socio) throws SQLException {
		String sql = "UPDATE socios SET ci = ?, nombre_completo = ?, telefono = ?, estado_activo = ?, tipo_socio = ?, "
				+ "rude = ?, curso = ?, paralelo = ?, item = ?, especialidad = ? WHERE id_socio = ?";
		dConexion conexion = new dConexion();
		try (Connection c = conexion.conectar();
				PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setString(1, socio.getCi().trim());
			ps.setString(2, socio.getNombreCompleto().trim());
			ps.setString(3, socio.getTelefono() != null ? socio.getTelefono().trim() : "");
			ps.setBoolean(4, socio.isEstadoActivo());

			if (socio instanceof Estudiante) {
				Estudiante est = (Estudiante) socio;
				ps.setString(5, "ESTUDIANTE");
				ps.setString(6, est.getRude().trim());
				ps.setString(7, est.getCurso().trim());
				ps.setString(8, est.getParalelo().trim());
				ps.setNull(9, Types.VARCHAR);
				ps.setNull(10, Types.VARCHAR);
			} else if (socio instanceof Docente) {
				Docente doc = (Docente) socio;
				ps.setString(5, "DOCENTE");
				ps.setNull(6, Types.VARCHAR);
				ps.setNull(7, Types.VARCHAR);
				ps.setNull(8, Types.VARCHAR);
				ps.setString(9, doc.getItem().trim());
				ps.setString(10, doc.getEspecialidad().trim());
			} else {
				throw new SQLException("Tipo de socio no soportado.");
			}

			ps.setInt(11, socio.getIdSocio());
			return ps.executeUpdate() > 0;
		}
	}

	public boolean actualizarEstado(int idSocio, boolean activo) throws SQLException {
		String sql = "UPDATE socios SET estado_activo = ? WHERE id_socio = ?";
		dConexion conexion = new dConexion();
		try (Connection c = conexion.conectar();
				PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setBoolean(1, activo);
			ps.setInt(2, idSocio);
			return ps.executeUpdate() > 0;
		}
	}

	public Socio buscarPorId(int idSocio) throws SQLException {
		String sql = "SELECT * FROM socios WHERE id_socio = ?";
		dConexion conexion = new dConexion();
		try (Connection c = conexion.conectar();
				PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idSocio);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapearSocio(rs);
				}
			}
		}
		return null;
	}

	public List<Socio> listarTodos() throws SQLException {
		List<Socio> lista = new ArrayList<>();
		String sql = "SELECT * FROM socios ORDER BY id_socio ASC";
		dConexion conexion = new dConexion();
		try (Connection c = conexion.conectar();
				PreparedStatement ps = c.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				lista.add(mapearSocio(rs));
			}
		}
		return lista;
	}

	public static Socio mapearSocio(ResultSet rs) throws SQLException {
		String tipo = rs.getString("tipo_socio");
		int id = rs.getInt("id_socio");
		String ci = rs.getString("ci");
		String nombre = rs.getString("nombre_completo");
		String tel = rs.getString("telefono");
		boolean activo = rs.getBoolean("estado_activo");

		if ("DOCENTE".equalsIgnoreCase(tipo)) {
			return new Docente(id, ci, nombre, tel, activo,
					rs.getString("item"),
					rs.getString("especialidad"));
		}
		return new Estudiante(id, ci, nombre, tel, activo,
				rs.getString("rude"),
				rs.getString("curso"),
				rs.getString("paralelo"));
	}
}
