package Logica;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReporteLibrosSolicitados implements IReportable, Serializable {
	private static final long serialVersionUID = 1L;

	private LocalDate fechaInicio;
	private LocalDate fechaFin;
	private int totalPrestamosPeriodo;
	private List<Libro> librosRanking;
	private List<Integer> cantidadesRanking;

	public ReporteLibrosSolicitados() {
		this.fechaInicio = LocalDate.now().minusMonths(1);
		this.fechaFin = LocalDate.now();
		this.librosRanking = new ArrayList<>();
		this.cantidadesRanking = new ArrayList<>();
	}

	public ReporteLibrosSolicitados(LocalDate fechaInicio, LocalDate fechaFin) {
		this.fechaInicio = fechaInicio;
		this.fechaFin = fechaFin;
		this.librosRanking = new ArrayList<>();
		this.cantidadesRanking = new ArrayList<>();
	}

	public LocalDate getFechaInicio() {
		return fechaInicio;
	}

	public void setFechaInicio(LocalDate fechaInicio) {
		this.fechaInicio = fechaInicio;
	}

	public LocalDate getFechaFin() {
		return fechaFin;
	}

	public void setFechaFin(LocalDate fechaFin) {
		this.fechaFin = fechaFin;
	}

	public int getTotalPrestamosPeriodo() {
		return totalPrestamosPeriodo;
	}

	public void setTotalPrestamosPeriodo(int totalPrestamosPeriodo) {
		this.totalPrestamosPeriodo = totalPrestamosPeriodo;
	}

	public List<Libro> getLibrosRanking() {
		return librosRanking;
	}

	public List<Integer> getCantidadesRanking() {
		return cantidadesRanking;
	}

	public void procesarRanking(List<Prestamo> prestamos) {
		this.totalPrestamosPeriodo = 0;
		this.librosRanking = new ArrayList<>();
		this.cantidadesRanking = new ArrayList<>();

		if (prestamos == null) {
			return;
		}

		Map<Integer, Libro> mapaLibros = new HashMap<>();
		Map<Integer, Integer> conteo = new HashMap<>();

		for (Prestamo p : prestamos) {
			if (p == null || p.getFechaPrestamo() == null) {
				continue;
			}
			boolean enRango = true;
			if (fechaInicio != null && p.getFechaPrestamo().isBefore(fechaInicio)) {
				enRango = false;
			}
			if (fechaFin != null && p.getFechaPrestamo().isAfter(fechaFin)) {
				enRango = false;
			}
			if (!enRango) {
				continue;
			}

			this.totalPrestamosPeriodo++;
			if (p.getDetalles() != null) {
				for (DetallePrestamo det : p.getDetalles()) {
					if (det.getLibro() != null) {
						int idLibro = det.getLibro().getIdLibro();
						mapaLibros.put(idLibro, det.getLibro());
						conteo.put(idLibro, conteo.getOrDefault(idLibro, 0) + det.getCantidad());
					}
				}
			}
		}

		List<Map.Entry<Integer, Integer>> ordenados = new ArrayList<>(conteo.entrySet());
		ordenados.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

		for (Map.Entry<Integer, Integer> entry : ordenados) {
			this.librosRanking.add(mapaLibros.get(entry.getKey()));
			this.cantidadesRanking.add(entry.getValue());
		}
	}

	@Override
	public String generarFormatoTexto() {
		StringBuilder sb = new StringBuilder();
		sb.append("=========================================================================\n");
		sb.append("              REPORTE DE LIBROS MÁS SOLICITADOS - BIBLIOTECA             \n");
		sb.append("=========================================================================\n");
		sb.append("Periodo consultado         : ")
				.append(fechaInicio != null ? fechaInicio : "Inicio")
				.append(" al ")
				.append(fechaFin != null ? fechaFin : "Actualidad").append("\n");
		sb.append("Total préstamos en periodo : ").append(totalPrestamosPeriodo).append("\n");
		sb.append("-------------------------------------------------------------------------\n");
		sb.append(String.format("%-4s %-18s %-28s %-14s %-6s%n", "#", "ISBN", "TÍTULO", "CATEGORÍA", "CANT."));
		sb.append("-------------------------------------------------------------------------\n");

		if (librosRanking.isEmpty()) {
			sb.append("No se registraron préstamos en el periodo seleccionado.\n");
		} else {
			for (int i = 0; i < librosRanking.size(); i++) {
				Libro lib = librosRanking.get(i);
				int cant = cantidadesRanking.get(i);
				String titulo = lib.getTitulo().length() > 26
						? lib.getTitulo().substring(0, 23) + "..."
						: lib.getTitulo();
				String cat = lib.getCategoria().length() > 13
						? lib.getCategoria().substring(0, 10) + "..."
						: lib.getCategoria();
				sb.append(String.format("%-4d %-18s %-28s %-14s %-6d%n",
						(i + 1), lib.getIsbn(), titulo, cat, cant));
			}
		}
		sb.append("=========================================================================\n");
		return sb.toString();
	}
}
