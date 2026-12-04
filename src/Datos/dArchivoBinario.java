package Datos;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import Logica.Libro;
import Logica.Prestamo;
import Logica.Socio;

public class dArchivoBinario {

	public void guardarRespaldo(String rutaArchivo, List<Libro> libros, List<Socio> socios, List<Prestamo> prestamos)
			throws IOException {
		try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(rutaArchivo))) {
			oos.writeObject(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
			oos.writeObject(libros);
			oos.writeObject(socios);
			oos.writeObject(prestamos);
		}
	}

	@SuppressWarnings("unchecked")
	public String leerResumenRespaldo(String rutaArchivo) throws IOException, ClassNotFoundException {
		try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(rutaArchivo))) {
			String fecha = (String) ois.readObject();
			List<Libro> libros = (List<Libro>) ois.readObject();
			List<Socio> socios = (List<Socio>) ois.readObject();
			List<Prestamo> prestamos = (List<Prestamo>) ois.readObject();

			StringBuilder sb = new StringBuilder();
			sb.append("=========================================================\n");
			sb.append("        RESUMEN DE RESPALDO BINARIO (.DAT)               \n");
			sb.append("=========================================================\n");
			sb.append("Archivo           : ").append(rutaArchivo).append("\n");
			sb.append("Fecha de respaldo : ").append(fecha).append("\n");
			sb.append("Libros guardados  : ").append(libros.size()).append("\n");
			sb.append("Socios guardados  : ").append(socios.size()).append("\n");
			sb.append("Préstamos         : ").append(prestamos.size()).append("\n");
			sb.append("---------------------------------------------------------\n");
			sb.append("MUESTRA DE CATÁLOGO RESPALDADO:\n");
			int limite = Math.min(libros.size(), 10);
			for (int i = 0; i < limite; i++) {
				Libro l = libros.get(i);
				sb.append(" - [").append(l.getIsbn()).append("] ").append(l.getTitulo())
						.append(" (Stock: ").append(l.getStockDisponible()).append(")\n");
			}
			sb.append("=========================================================\n");
			return sb.toString();
		}
	}
}
