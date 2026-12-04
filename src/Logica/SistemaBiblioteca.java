package Logica;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import Datos.dArchivoBinario;
import Datos.dArchivoTexto;
import Datos.dConexion;
import Datos.daoDevolucion;
import Datos.daoLibro;
import Datos.daoMulta;
import Datos.daoPrestamo;
import Datos.daoSocio;

public class SistemaBiblioteca {
	private String nombreBiblioteca;
	private List<Libro> catalogoLibros;
	private List<Socio> listaSocios;
	private List<Prestamo> historialPrestamos;

	private final daoLibro libroDAO;
	private final daoSocio socioDAO;
	private final daoPrestamo prestamoDAO;
	private final daoDevolucion devolucionDAO;
	private final daoMulta multaDAO;
	private final dArchivoTexto archivoTexto;
	private final dArchivoBinario archivoBinario;

	public SistemaBiblioteca() {
		this("Biblioteca Escolar UCB");
	}

	public SistemaBiblioteca(String nombreBiblioteca) {
		this.nombreBiblioteca = nombreBiblioteca;
		this.catalogoLibros = new ArrayList<>();
		this.listaSocios = new ArrayList<>();
		this.historialPrestamos = new ArrayList<>();
		this.libroDAO = new daoLibro();
		this.socioDAO = new daoSocio();
		this.prestamoDAO = new daoPrestamo();
		this.devolucionDAO = new daoDevolucion();
		this.multaDAO = new daoMulta();
		this.archivoTexto = new dArchivoTexto();
		this.archivoBinario = new dArchivoBinario();
	}

	public String getNombreBiblioteca() {
		return nombreBiblioteca;
	}

	public void setNombreBiblioteca(String nombreBiblioteca) {
		this.nombreBiblioteca = nombreBiblioteca;
	}

	public List<Libro> getCatalogoLibros() {
		return catalogoLibros;
	}

	public void setCatalogoLibros(List<Libro> catalogoLibros) {
		this.catalogoLibros = catalogoLibros;
	}

	public List<Socio> getListaSocios() {
		return listaSocios;
	}

	public void setListaSocios(List<Socio> listaSocios) {
		this.listaSocios = listaSocios;
	}

	public List<Prestamo> getHistorialPrestamos() {
		return historialPrestamos;
	}

	public void setHistorialPrestamos(List<Prestamo> historialPrestamos) {
		this.historialPrestamos = historialPrestamos;
	}

	// ==================== MÉTODOS DEL DIAGRAMA UML ====================

	public List<Libro> buscarPorTitulo(String titulo) {
		String criterio = (titulo == null) ? "" : titulo.trim().toLowerCase();
		cargarCatalogoDesdeBD();
		List<Libro> resultados = new ArrayList<>();
		for (Libro l : catalogoLibros) {
			if (l.getTitulo() != null && l.getTitulo().toLowerCase().contains(criterio)) {
				resultados.add(l);
			}
		}
		return resultados;
	}

	public List<Libro> buscarPorAutor(String autor) {
		String criterio = (autor == null) ? "" : autor.trim().toLowerCase();
		cargarCatalogoDesdeBD();
		List<Libro> resultados = new ArrayList<>();
		for (Libro l : catalogoLibros) {
			if (l.getAutor() != null && l.getAutor().toLowerCase().contains(criterio)) {
				resultados.add(l);
			}
		}
		return resultados;
	}

	public List<Libro> buscarPorCategoria(String categoria) {
		String criterio = (categoria == null) ? "" : categoria.trim().toLowerCase();
		cargarCatalogoDesdeBD();
		List<Libro> resultados = new ArrayList<>();
		for (Libro l : catalogoLibros) {
			if (l.getCategoria() != null && l.getCategoria().toLowerCase().contains(criterio)) {
				resultados.add(l);
			}
		}
		return resultados;
	}

	public void registrarPrestamo(Prestamo prestamo) {
		if (prestamo == null) {
			throw new IllegalArgumentException("El préstamo no puede ser nulo.");
		}
		if (prestamo.getSocio() == null) {
			throw new IllegalArgumentException("Debe seleccionar un socio para registrar el préstamo.");
		}
		if (!prestamo.getSocio().isEstadoActivo()) {
			throw new IllegalStateException("El socio seleccionado se encuentra INACTIVO y no puede realizar préstamos.");
		}
		if (prestamo.getDetalles() == null || prestamo.getDetalles().isEmpty()) {
			throw new IllegalArgumentException("Debe agregar al menos un libro al préstamo.");
		}
		if (prestamo.getFechaPrestamo() == null || prestamo.getFechaDevolucionPrevista() == null) {
			throw new IllegalArgumentException("Las fechas del préstamo y devolución prevista son obligatorias.");
		}
		if (prestamo.getFechaDevolucionPrevista().isBefore(prestamo.getFechaPrestamo())) {
			throw new IllegalArgumentException("La fecha de devolución prevista no puede ser anterior a la fecha de préstamo.");
		}

		try {
			int prestamosActivos = prestamoDAO.contarPrestamosActivosPorSocio(prestamo.getSocio().getIdSocio());
			int limite = prestamo.getSocio().obtenerLimitePrestamos();
			if (prestamosActivos >= limite) {
				throw new IllegalStateException("El socio alcanzó su límite máximo de préstamos activos ("
						+ limite + " préstamos). Debe devolver algún préstamo antes de solicitar otro.");
			}

			for (DetallePrestamo det : prestamo.getDetalles()) {
				Libro actualBD = libroDAO.buscarPorId(det.getLibro().getIdLibro());
				if (actualBD == null) {
					throw new IllegalStateException("El libro \"" + det.getLibro().getTitulo() + "\" no existe o fue dado de baja.");
				}
				det.setLibro(actualBD);
				if (!det.validarCantidad()) {
					throw new IllegalStateException("Stock insuficiente para \"" + actualBD.getTitulo()
							+ "\". Disponible: " + actualBD.getStockDisponible()
							+ ", solicitado: " + det.getCantidad() + ".");
				}
			}

			prestamo.setEstado("ACTIVO");
			prestamoDAO.insertarConTransaccion(prestamo);

			for (DetallePrestamo det : prestamo.getDetalles()) {
				det.getLibro().actualizarStock(-det.getCantidad());
			}
			this.historialPrestamos.add(0, prestamo);
			cargarCatalogoDesdeBD();
			archivoTexto.registrarLog("PRÉSTAMO #" + prestamo.getIdPrestamo()
					+ " registrado para " + prestamo.getSocio().getNombreCompleto());
		} catch (SQLException e) {
			archivoTexto.registrarLog("ERROR SQL al registrar préstamo: " + e.getMessage());
			throw new RuntimeException("Error de base de datos al registrar el préstamo: " + e.getMessage(), e);
		}
	}

	public ReporteLibrosSolicitados generarReporteMasSolicitados() {
		return generarReporteMasSolicitados(LocalDate.now().minusYears(1), LocalDate.now().plusDays(1));
	}

	public ReporteLibrosSolicitados generarReporteMasSolicitados(LocalDate fechaInicio, LocalDate fechaFin) {
		if (fechaInicio != null && fechaFin != null && fechaFin.isBefore(fechaInicio)) {
			throw new IllegalArgumentException("La fecha fin no puede ser anterior a la fecha de inicio.");
		}
		cargarHistorialPrestamosDesdeBD();
		ReporteLibrosSolicitados reporte = new ReporteLibrosSolicitados(fechaInicio, fechaFin);
		reporte.procesarRanking(this.historialPrestamos);
		return reporte;
	}

	// ==================== COORDINACIÓN DE CAPAS (LÓGICA -> DATOS) ====================

	public boolean probarConexionBD() {
		return dConexion.probarConexion();
	}

	public void cargarTodoDesdeBD() {
		cargarCatalogoDesdeBD();
		cargarSociosDesdeBD();
		cargarHistorialPrestamosDesdeBD();
	}

	public List<Libro> cargarCatalogoDesdeBD() {
		try {
			this.catalogoLibros = libroDAO.listarActivos();
			return this.catalogoLibros;
		} catch (SQLException e) {
			archivoTexto.registrarLog("ERROR SQL al listar libros: " + e.getMessage());
			throw new RuntimeException("No se pudo cargar el catálogo de libros: " + e.getMessage(), e);
		}
	}

	public void registrarLibro(Libro libro) {
		validarLibro(libro);
		try {
			libroDAO.insertar(libro);
			cargarCatalogoDesdeBD();
			archivoTexto.registrarLog("LIBRO registrado: " + libro.getTitulo() + " (ISBN: " + libro.getIsbn() + ")");
		} catch (SQLException e) {
			archivoTexto.registrarLog("ERROR SQL al registrar libro: " + e.getMessage());
			if (e.getMessage() != null && e.getMessage().toLowerCase().contains("duplicate")) {
				throw new IllegalArgumentException("Ya existe un libro registrado con el ISBN: " + libro.getIsbn());
			}
			throw new RuntimeException("Error al guardar libro en la base de datos: " + e.getMessage(), e);
		}
	}

	public void actualizarLibro(Libro libro) {
		if (libro == null || libro.getIdLibro() <= 0) {
			throw new IllegalArgumentException("Debe seleccionar un libro válido para modificar.");
		}
		validarLibro(libro);
		try {
			libroDAO.actualizar(libro);
			cargarCatalogoDesdeBD();
			archivoTexto.registrarLog("LIBRO actualizado ID=" + libro.getIdLibro() + ": " + libro.getTitulo());
		} catch (SQLException e) {
			archivoTexto.registrarLog("ERROR SQL al actualizar libro: " + e.getMessage());
			if (e.getMessage() != null && e.getMessage().toLowerCase().contains("duplicate")) {
				throw new IllegalArgumentException("El ISBN ingresado ya pertenece a otro libro.");
			}
			throw new RuntimeException("Error al actualizar el libro: " + e.getMessage(), e);
		}
	}

	public void darDeBajaLibro(int idLibro) {
		if (idLibro <= 0) {
			throw new IllegalArgumentException("Debe seleccionar un libro para dar de baja.");
		}
		try {
			libroDAO.darDeBajaLogica(idLibro);
			cargarCatalogoDesdeBD();
			archivoTexto.registrarLog("LIBRO dado de baja lógica ID=" + idLibro);
		} catch (SQLException e) {
			archivoTexto.registrarLog("ERROR SQL al dar de baja libro: " + e.getMessage());
			throw new RuntimeException("Error al dar de baja el libro: " + e.getMessage(), e);
		}
	}

	private void validarLibro(Libro libro) {
		if (libro == null) {
			throw new IllegalArgumentException("Los datos del libro son obligatorios.");
		}
		if (libro.getIsbn() == null || libro.getIsbn().trim().isEmpty()) {
			throw new IllegalArgumentException("El ISBN del libro es obligatorio.");
		}
		if (libro.getTitulo() == null || libro.getTitulo().trim().isEmpty()) {
			throw new IllegalArgumentException("El título del libro es obligatorio.");
		}
		if (libro.getAutor() == null || libro.getAutor().trim().isEmpty()) {
			throw new IllegalArgumentException("El autor del libro es obligatorio.");
		}
		if (libro.getCategoria() == null || libro.getCategoria().trim().isEmpty()) {
			throw new IllegalArgumentException("La categoría del libro es obligatoria.");
		}
		if (libro.getStockDisponible() < 0) {
			throw new IllegalArgumentException("El stock disponible no puede ser negativo.");
		}
	}

	// ==================== GESTIÓN DE SOCIOS ====================

	public List<Socio> cargarSociosDesdeBD() {
		try {
			this.listaSocios = socioDAO.listarTodos();
			return this.listaSocios;
		} catch (SQLException e) {
			archivoTexto.registrarLog("ERROR SQL al listar socios: " + e.getMessage());
			throw new RuntimeException("No se pudo cargar la lista de socios: " + e.getMessage(), e);
		}
	}

	public List<Socio> buscarSocios(String criterio) {
		String filtro = (criterio == null) ? "" : criterio.trim().toLowerCase();
		cargarSociosDesdeBD();
		List<Socio> resultados = new ArrayList<>();
		for (Socio s : listaSocios) {
			boolean coincide = (s.getNombreCompleto() != null && s.getNombreCompleto().toLowerCase().contains(filtro))
					|| (s.getCi() != null && s.getCi().toLowerCase().contains(filtro));
			if (s instanceof Estudiante) {
				Estudiante est = (Estudiante) s;
				coincide = coincide
						|| (est.getRude() != null && est.getRude().toLowerCase().contains(filtro))
						|| (est.getCurso() != null && est.getCurso().toLowerCase().contains(filtro));
			} else if (s instanceof Docente) {
				Docente doc = (Docente) s;
				coincide = coincide
						|| (doc.getItem() != null && doc.getItem().toLowerCase().contains(filtro))
						|| (doc.getEspecialidad() != null && doc.getEspecialidad().toLowerCase().contains(filtro));
			}
			if (coincide) {
				resultados.add(s);
			}
		}
		return resultados;
	}

	public void registrarSocio(Socio socio) {
		validarSocio(socio);
		try {
			socioDAO.insertar(socio);
			cargarSociosDesdeBD();
			archivoTexto.registrarLog("SOCIO registrado: " + socio.getNombreCompleto() + " (CI: " + socio.getCi() + ")");
		} catch (SQLException e) {
			archivoTexto.registrarLog("ERROR SQL al registrar socio: " + e.getMessage());
			if (e.getMessage() != null && e.getMessage().toLowerCase().contains("duplicate")) {
				throw new IllegalArgumentException("Ya existe un socio registrado con el CI: " + socio.getCi());
			}
			throw new RuntimeException("Error al registrar socio: " + e.getMessage(), e);
		}
	}

	public void actualizarSocio(Socio socio) {
		if (socio == null || socio.getIdSocio() <= 0) {
			throw new IllegalArgumentException("Debe seleccionar un socio válido para actualizar.");
		}
		validarSocio(socio);
		try {
			socioDAO.actualizar(socio);
			cargarSociosDesdeBD();
			archivoTexto.registrarLog("SOCIO actualizado ID=" + socio.getIdSocio() + ": " + socio.getNombreCompleto());
		} catch (SQLException e) {
			archivoTexto.registrarLog("ERROR SQL al actualizar socio: " + e.getMessage());
			if (e.getMessage() != null && e.getMessage().toLowerCase().contains("duplicate")) {
				throw new IllegalArgumentException("El CI ingresado ya pertenece a otro socio.");
			}
			throw new RuntimeException("Error al actualizar socio: " + e.getMessage(), e);
		}
	}

	public void cambiarEstadoSocio(int idSocio, boolean activo) {
		if (idSocio <= 0) {
			throw new IllegalArgumentException("Debe seleccionar un socio válido.");
		}
		try {
			socioDAO.actualizarEstado(idSocio, activo);
			cargarSociosDesdeBD();
			archivoTexto.registrarLog("SOCIO ID=" + idSocio + " cambió estado a " + (activo ? "ACTIVO" : "INACTIVO"));
		} catch (SQLException e) {
			archivoTexto.registrarLog("ERROR SQL al cambiar estado de socio: " + e.getMessage());
			throw new RuntimeException("Error al actualizar el estado del socio: " + e.getMessage(), e);
		}
	}

	private void validarSocio(Socio socio) {
		if (socio == null) {
			throw new IllegalArgumentException("Los datos del socio son obligatorios.");
		}
		if (socio.getCi() == null || socio.getCi().trim().isEmpty()) {
			throw new IllegalArgumentException("El número de CI es obligatorio.");
		}
		if (socio.getNombreCompleto() == null || socio.getNombreCompleto().trim().isEmpty()) {
			throw new IllegalArgumentException("El nombre completo del socio es obligatorio.");
		}
		if (socio instanceof Estudiante) {
			Estudiante est = (Estudiante) socio;
			if (est.getRude() == null || est.getRude().trim().isEmpty()) {
				throw new IllegalArgumentException("El código RUDE es obligatorio para estudiantes.");
			}
			if (est.getCurso() == null || est.getCurso().trim().isEmpty()) {
				throw new IllegalArgumentException("El curso es obligatorio para estudiantes.");
			}
			if (est.getParalelo() == null || est.getParalelo().trim().isEmpty()) {
				throw new IllegalArgumentException("El paralelo es obligatorio para estudiantes.");
			}
		} else if (socio instanceof Docente) {
			Docente doc = (Docente) socio;
			if (doc.getItem() == null || doc.getItem().trim().isEmpty()) {
				throw new IllegalArgumentException("El número de Ítem es obligatorio para docentes.");
			}
			if (doc.getEspecialidad() == null || doc.getEspecialidad().trim().isEmpty()) {
				throw new IllegalArgumentException("La especialidad es obligatoria para docentes.");
			}
		}
	}

	// ==================== PRÉSTAMOS, DEVOLUCIONES Y MULTAS ====================

	public List<Prestamo> cargarHistorialPrestamosDesdeBD() {
		try {
			this.historialPrestamos = prestamoDAO.listarTodos();
			return this.historialPrestamos;
		} catch (SQLException e) {
			archivoTexto.registrarLog("ERROR SQL al cargar préstamos: " + e.getMessage());
			throw new RuntimeException("No se pudo cargar el historial de préstamos: " + e.getMessage(), e);
		}
	}

	public List<Prestamo> obtenerPrestamosActivos() {
		cargarHistorialPrestamosDesdeBD();
		List<Prestamo> activos = new ArrayList<>();
		for (Prestamo p : historialPrestamos) {
			if ("ACTIVO".equalsIgnoreCase(p.getEstado())) {
				activos.add(p);
			}
		}
		return activos;
	}

	public Devolucion procesarDevolucion(Prestamo prestamo, LocalDate fechaReal, String observaciones,
			ICalculoMulta estrategia) {
		if (prestamo == null || prestamo.getIdPrestamo() <= 0) {
			throw new IllegalArgumentException("Debe seleccionar un préstamo activo para devolver.");
		}
		Devolucion dev = prestamo.registrarDevolucion(fechaReal);
		dev.setObservaciones(observaciones != null ? observaciones.trim() : "");
		int diasRetraso = dev.calcularDiasRetraso(prestamo.getFechaDevolucionPrevista());

		Multa multaGenerada = null;
		if (diasRetraso > 0) {
			multaGenerada = dev.generarMulta(estrategia);
		}

		try {
			devolucionDAO.registrarDevolucionConTransaccion(prestamo, dev, multaGenerada);
			cargarCatalogoDesdeBD();
			cargarHistorialPrestamosDesdeBD();
			archivoTexto.registrarLog("DEVOLUCIÓN registrada para Préstamo #" + prestamo.getIdPrestamo()
					+ " | Retraso: " + diasRetraso + " día(s)"
					+ (multaGenerada != null ? " | Multa: Bs. " + multaGenerada.getMontoTotal() : ""));
			return dev;
		} catch (SQLException e) {
			prestamo.setEstado("ACTIVO");
			prestamo.setDevolucion(null);
			archivoTexto.registrarLog("ERROR SQL al registrar devolución: " + e.getMessage());
			throw new RuntimeException("Error al registrar la devolución en la base de datos: " + e.getMessage(), e);
		}
	}

	public List<Multa> obtenerTodasLasMultas() {
		try {
			return multaDAO.listarTodas();
		} catch (SQLException e) {
			archivoTexto.registrarLog("ERROR SQL al listar multas: " + e.getMessage());
			throw new RuntimeException("No se pudo cargar la lista de multas: " + e.getMessage(), e);
		}
	}

	public List<String[]> obtenerResumenMultasTabla() {
		try {
			return multaDAO.listarResumenConSocio();
		} catch (SQLException e) {
			archivoTexto.registrarLog("ERROR SQL al listar resumen de multas: " + e.getMessage());
			throw new RuntimeException("No se pudo cargar el detalle de multas: " + e.getMessage(), e);
		}
	}

	public Multa buscarMultaPorId(int idMulta) {
		try {
			return multaDAO.buscarPorId(idMulta);
		} catch (SQLException e) {
			throw new RuntimeException("Error al consultar la multa: " + e.getMessage(), e);
		}
	}

	public void pagarMulta(int idMulta) {
		if (idMulta <= 0) {
			throw new IllegalArgumentException("Debe seleccionar una multa para registrar el pago.");
		}
		try {
			Multa m = multaDAO.buscarPorId(idMulta);
			if (m == null) {
				throw new IllegalArgumentException("No se encontró la multa seleccionada.");
			}
			m.registrarPago();
			multaDAO.marcarComoPagada(idMulta);
			archivoTexto.registrarLog("MULTA #" + idMulta + " marcada como PAGADA (Bs. " + m.getMontoTotal() + ")");
		} catch (SQLException e) {
			archivoTexto.registrarLog("ERROR SQL al pagar multa: " + e.getMessage());
			throw new RuntimeException("Error al actualizar el pago de la multa: " + e.getMessage(), e);
		}
	}

	// ==================== ARCHIVOS DE TEXTO Y BINARIOS ====================

	public void exportarReporteTexto(IReportable reportable, String rutaArchivo) {
		if (reportable == null) {
			throw new IllegalArgumentException("No existe un reporte generado para exportar.");
		}
		try {
			archivoTexto.guardarTexto(rutaArchivo, reportable.generarFormatoTexto());
			archivoTexto.registrarLog("ARCHIVO TXT exportado en: " + rutaArchivo);
		} catch (IOException e) {
			throw new RuntimeException("No se pudo exportar el archivo de texto: " + e.getMessage(), e);
		}
	}

	public void guardarRespaldoBinario(String rutaArchivo) {
		cargarTodoDesdeBD();
		try {
			archivoBinario.guardarRespaldo(rutaArchivo, catalogoLibros, listaSocios, historialPrestamos);
			archivoTexto.registrarLog("RESPALDO BINARIO guardado en: " + rutaArchivo);
		} catch (IOException e) {
			throw new RuntimeException("No se pudo guardar el respaldo binario: " + e.getMessage(), e);
		}
	}

	public String leerResumenRespaldoBinario(String rutaArchivo) {
		try {
			return archivoBinario.leerResumenRespaldo(rutaArchivo);
		} catch (IOException | ClassNotFoundException e) {
			throw new RuntimeException("No se pudo leer el archivo binario: " + e.getMessage(), e);
		}
	}

	public String leerLogEventos() {
		return archivoTexto.leerLog();
	}
}
