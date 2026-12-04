package Datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import Logica.Libro;

public class daoLibro {

	public boolean insertar(Libro libro) throws SQLException {
		String sql = "INSERT INTO libros (isbn, titulo, autor, categoria, stock_disponible, activo) VALUES (?, ?, ?, ?, ?, 1)";
		dConexion conexion = new dConexion();
		try (Connection c = conexion.conectar();
				PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, libro.getIsbn().trim());
			ps.setString(2, libro.getTitulo().trim());
			ps.setString(3, libro.getAutor().trim());
			ps.setString(4, libro.getCategoria().trim());
			ps.setInt(5, libro.getStockDisponible());

			int filas = ps.executeUpdate();
			if (filas > 0) {
				try (ResultSet keys = ps.getGeneratedKeys()) {
					if (keys.next()) {
						libro.setIdLibro(keys.getInt(1));
					}
				}
				return true;
			}
			return false;
		}
	}

	public boolean actualizar(Libro libro) throws SQLException {
		String sql = "UPDATE libros SET isbn = ?, titulo = ?, autor = ?, categoria = ?, stock_disponible = ? WHERE id_libro = ? AND activo = 1";
		dConexion conexion = new dConexion();
		try (Connection c = conexion.conectar();
				PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setString(1, libro.getIsbn().trim());
			ps.setString(2, libro.getTitulo().trim());
			ps.setString(3, libro.getAutor().trim());
			ps.setString(4, libro.getCategoria().trim());
			ps.setInt(5, libro.getStockDisponible());
			ps.setInt(6, libro.getIdLibro());
			return ps.executeUpdate() > 0;
		}
	}

	public boolean darDeBajaLogica(int idLibro) throws SQLException {
		String sql = "UPDATE libros SET activo = 0 WHERE id_libro = ?";
		dConexion conexion = new dConexion();
		try (Connection c = conexion.conectar();
				PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idLibro);
			return ps.executeUpdate() > 0;
		}
	}

	public Libro buscarPorId(int idLibro) throws SQLException {
		String sql = "SELECT id_libro, isbn, titulo, autor, categoria, stock_disponible FROM libros WHERE id_libro = ? AND activo = 1";
		dConexion conexion = new dConexion();
		try (Connection c = conexion.conectar();
				PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, idLibro);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapearLibro(rs);
				}
			}
		}
		return null;
	}

	public List<Libro> listarActivos() throws SQLException {
		List<Libro> lista = new ArrayList<>();
		String sql = "SELECT id_libro, isbn, titulo, autor, categoria, stock_disponible FROM libros WHERE activo = 1 ORDER BY id_libro ASC";
		dConexion conexion = new dConexion();
		try (Connection c = conexion.conectar();
				PreparedStatement ps = c.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				lista.add(mapearLibro(rs));
			}
		}
		return lista;
	}

	private Libro mapearLibro(ResultSet rs) throws SQLException {
		return new Libro(
				rs.getInt("id_libro"),
				rs.getString("isbn"),
				rs.getString("titulo"),
				rs.getString("autor"),
				rs.getString("categoria"),
				rs.getInt("stock_disponible"));
	}
}
