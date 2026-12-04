package Datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class dConexion {
	private static String url = "jdbc:mysql://localhost:3306/db_biblioteca_escolar?useSSL=false&serverTimezone=America/La_Paz&allowPublicKeyRetrieval=true";
	private static String usuario = "root";
	private static String clave = "";

	public static void configurar(String nuevaUrl, String nuevoUsuario, String nuevaClave) {
		url = nuevaUrl;
		usuario = nuevoUsuario;
		clave = nuevaClave;
	}

	public Connection conectar() throws SQLException {
		return DriverManager.getConnection(url, usuario, clave);
	}

	public void desconectar(Connection con) {
		if (con != null) {
			try {
				if (!con.isClosed()) {
					con.close();
				}
			} catch (SQLException e) {
				System.err.println("Error al cerrar la conexión: " + e.getMessage());
			}
		}
	}

	public static boolean probarConexion() {
		dConexion cn = new dConexion();
		try (Connection c = cn.conectar()) {
			return c != null && !c.isClosed();
		} catch (SQLException e) {
			System.err.println("Error de conexión MySQL: " + e.getMessage());
			return false;
		}
	}
}
