package Datos;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class dArchivoTexto {
	private static final String RUTA_LOG = "biblioteca_log.txt";
	private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	public void guardarTexto(String rutaArchivo, String contenido) throws IOException {
		try (BufferedWriter writer = new BufferedWriter(
				new OutputStreamWriter(new FileOutputStream(rutaArchivo, false), StandardCharsets.UTF_8))) {
			writer.write(contenido);
		}
	}

	public void registrarLog(String mensaje) {
		try (BufferedWriter writer = new BufferedWriter(
				new OutputStreamWriter(new FileOutputStream(RUTA_LOG, true), StandardCharsets.UTF_8))) {
			writer.write("[" + LocalDateTime.now().format(FORMATO_FECHA) + "] " + mensaje);
			writer.newLine();
		} catch (IOException e) {
			System.err.println("No se pudo escribir en el log técnico: " + e.getMessage());
		}
	}

	public String leerLog() {
		File archivo = new File(RUTA_LOG);
		if (!archivo.exists()) {
			return "Aún no existen eventos registrados en biblioteca_log.txt.";
		}
		StringBuilder sb = new StringBuilder();
		try (BufferedReader reader = new BufferedReader(
				new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {
			String linea;
			while ((linea = reader.readLine()) != null) {
				sb.append(linea).append("\n");
			}
		} catch (IOException e) {
			return "Error al leer el archivo de log: " + e.getMessage();
		}
		return sb.toString();
	}
}
