package Presentacion;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import Logica.DetallePrestamo;
import Logica.Libro;
import Logica.Prestamo;
import Logica.SistemaBiblioteca;
import Logica.Socio;

public class pPrestamos extends JPanel {
	private static final long serialVersionUID = 1L;

	private final SistemaBiblioteca sistema;
	private Prestamo prestamoEnCurso;
	private List<Prestamo> historialActual;

	private JComboBox<Socio> cboSocio;
	private JComboBox<Libro> cboLibro;
	private JTextField txtCantidad;
	private JTextField txtFechaPrestamo;
	private JTextField txtFechaPrevista;

	private JTable tablaCarrito;
	private DefaultTableModel modeloCarrito;

	private JTable tablaHistorial;
	private DefaultTableModel modeloHistorial;

	public pPrestamos(SistemaBiblioteca sistema) {
		this.sistema = sistema;
		this.prestamoEnCurso = new Prestamo();
		this.historialActual = new ArrayList<>();

		setLayout(new BorderLayout(12, 12));
		setBackground(EstiloUI.FONDO_APP);
		setBorder(new EmptyBorder(16, 18, 16, 18));

		// === PANEL SUPERIOR: NUEVO PRÉSTAMO ===
		JPanel panelNuevo = EstiloUI.crearTarjeta("Registrar Nuevo Préstamo");
		panelNuevo.setLayout(new BorderLayout(10, 10));

		JPanel formDatos = new JPanel(new GridBagLayout());
		formDatos.setOpaque(false);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 8, 5, 8);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		cboSocio = new JComboBox<>();
		cboSocio.setFont(EstiloUI.FUENTE_NORMAL);
		cboLibro = new JComboBox<>();
		cboLibro.setFont(EstiloUI.FUENTE_NORMAL);
		txtCantidad = EstiloUI.crearCampoTexto(6);
		txtCantidad.setText("1");
		txtFechaPrestamo = EstiloUI.crearCampoTexto(10);
		txtFechaPrestamo.setText(LocalDate.now().toString());
		txtFechaPrevista = EstiloUI.crearCampoTexto(10);
		txtFechaPrevista.setText(LocalDate.now().plusDays(7).toString());

		gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
		formDatos.add(EstiloUI.crearEtiqueta("Socio Activo *:"), gbc);
		gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 0.7;
		formDatos.add(cboSocio, gbc);

		gbc.gridwidth = 1;
		gbc.gridx = 4; gbc.weightx = 0;
		formDatos.add(EstiloUI.crearEtiqueta("Fecha Préstamo (AAAA-MM-DD):"), gbc);
		gbc.gridx = 5; gbc.weightx = 0.3;
		formDatos.add(txtFechaPrestamo, gbc);

		gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
		formDatos.add(EstiloUI.crearEtiqueta("Libro Disponible *:"), gbc);
		gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 0.55;
		formDatos.add(cboLibro, gbc);

		gbc.gridwidth = 1;
		gbc.gridx = 3; gbc.weightx = 0.15;
		JPanel pnlCant = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
		pnlCant.setOpaque(false);
		pnlCant.add(EstiloUI.crearEtiqueta("Cant.:"));
		pnlCant.add(txtCantidad);
		formDatos.add(pnlCant, gbc);

		gbc.gridx = 4; gbc.weightx = 0;
		formDatos.add(EstiloUI.crearEtiqueta("Devolución Prevista (AAAA-MM-DD):"), gbc);
		gbc.gridx = 5; gbc.weightx = 0.3;
		formDatos.add(txtFechaPrevista, gbc);

		panelNuevo.add(formDatos, BorderLayout.NORTH);

		// Tabla de libros en el carrito del préstamo
		String[] colsCarrito = { "ID Libro", "ISBN", "Título", "Autor", "Cantidad" };
		modeloCarrito = new DefaultTableModel(colsCarrito, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		tablaCarrito = new JTable(modeloCarrito);
		tablaCarrito.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		EstiloUI.estilizarTabla(tablaCarrito);
		JScrollPane spCarrito = new JScrollPane(tablaCarrito);
		spCarrito.setPreferredSize(new Dimension(600, 125));
		panelNuevo.add(spCarrito, BorderLayout.CENTER);

		// Botones estrictamente separados para el carrito y registro
		JPanel accionesNuevo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
		accionesNuevo.setOpaque(false);

		JButton btnAgregarLibro = EstiloUI.crearBoton("Agregar Libro", EstiloUI.AZUL_ACENTO,
				"Añadir el libro y cantidad seleccionados al detalle del préstamo");
		btnAgregarLibro.addActionListener(e -> agregarLibroAlPrestamo());

		JButton btnQuitarLibro = EstiloUI.crearBoton("Quitar Libro", EstiloUI.AMBAR_ACCION,
				"Quitar únicamente el libro seleccionado del detalle actual");
		btnQuitarLibro.addActionListener(e -> quitarLibroSeleccionado());

		JButton btnVaciar = EstiloUI.crearBoton("Vaciar Lista", EstiloUI.GRIS_ACCION,
				"Eliminar todos los libros del detalle actual");
		btnVaciar.addActionListener(e -> vaciarCarrito());

		JButton btnConfirmar = EstiloUI.crearBoton("Confirmar Préstamo", EstiloUI.VERDE_ACCION,
				"Guardar el préstamo en la base de datos y descontar stock");
		btnConfirmar.addActionListener(e -> confirmarPrestamo());

		accionesNuevo.add(btnAgregarLibro);
		accionesNuevo.add(btnQuitarLibro);
		accionesNuevo.add(btnVaciar);
		accionesNuevo.add(btnConfirmar);
		panelNuevo.add(accionesNuevo, BorderLayout.SOUTH);

		// === PANEL INFERIOR: HISTORIAL DE PRÉSTAMOS ===
		JPanel panelHistorial = EstiloUI.crearTarjeta("Historial de Préstamos Registrados");
		panelHistorial.setLayout(new BorderLayout(8, 8));

		JPanel barraHistorial = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
		barraHistorial.setOpaque(false);

		JButton btnVerDetalle = EstiloUI.crearBoton("Ver Detalle del Préstamo", EstiloUI.AZUL_MEDIO,
				"Ver los libros incluidos y el estado de devolución del préstamo seleccionado");
		btnVerDetalle.addActionListener(e -> verDetallePrestamo());

		JButton btnActualizarHistorial = EstiloUI.crearBoton("Actualizar Historial", EstiloUI.AZUL_ACENTO,
				"Recargar la tabla de préstamos y stock disponible");
		btnActualizarHistorial.addActionListener(e -> refrescarDatos());

		barraHistorial.add(btnVerDetalle);
		barraHistorial.add(btnActualizarHistorial);
		panelHistorial.add(barraHistorial, BorderLayout.NORTH);

		String[] colsHist = { "ID", "Socio", "CI", "Fecha Préstamo", "Devolución Prevista", "Ejemplares", "Estado" };
		modeloHistorial = new DefaultTableModel(colsHist, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		tablaHistorial = new JTable(modeloHistorial);
		tablaHistorial.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		EstiloUI.estilizarTabla(tablaHistorial);
		panelHistorial.add(new JScrollPane(tablaHistorial), BorderLayout.CENTER);

		JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelNuevo, panelHistorial);
		split.setResizeWeight(0.48);
		split.setDividerSize(8);
		split.setBorder(null);
		add(split, BorderLayout.CENTER);
	}

	public void refrescarDatos() {
		try {
			List<Socio> socios = sistema.cargarSociosDesdeBD();
			cboSocio.removeAllItems();
			for (Socio s : socios) {
				if (s.isEstadoActivo()) {
					cboSocio.addItem(s);
				}
			}

			List<Libro> libros = sistema.cargarCatalogoDesdeBD();
			cboLibro.removeAllItems();
			for (Libro l : libros) {
				if (l.verificarDisponibilidad()) {
					cboLibro.addItem(l);
				}
			}

			historialActual = sistema.cargarHistorialPrestamosDesdeBD();
			modeloHistorial.setRowCount(0);
			for (Prestamo p : historialActual) {
				String estadoMostrar = p.estaVencido() ? "ACTIVO (VENCIDO)" : p.getEstado();
				modeloHistorial.addRow(new Object[] {
						p.getIdPrestamo(),
						p.getSocio() != null ? p.getSocio().getNombreCompleto() : "",
						p.getSocio() != null ? p.getSocio().getCi() : "",
						p.getFechaPrestamo(),
						p.getFechaDevolucionPrevista(),
						p.getTotalEjemplares(),
						estadoMostrar
				});
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error al cargar datos de préstamos: " + ex.getMessage(),
					"Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void agregarLibroAlPrestamo() {
		try {
			Libro seleccionado = (Libro) cboLibro.getSelectedItem();
			if (seleccionado == null) {
				JOptionPane.showMessageDialog(this, "No hay libros disponibles para seleccionar.",
						"Sin Disponibilidad", JOptionPane.WARNING_MESSAGE);
				return;
			}
			int cantidad;
			try {
				cantidad = Integer.parseInt(txtCantidad.getText().trim());
			} catch (NumberFormatException ex) {
				throw new IllegalArgumentException("La cantidad debe ser un número entero válido.");
			}
			DetallePrestamo detalle = new DetallePrestamo(0, cantidad, seleccionado);
			prestamoEnCurso.agregarDetalle(detalle);
			actualizarTablaCarrito();
			txtCantidad.setText("1");
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación de Préstamo", JOptionPane.WARNING_MESSAGE);
		}
	}

	private void quitarLibroSeleccionado() {
		int fila = tablaCarrito.getSelectedRow();
		if (fila < 0) {
			JOptionPane.showMessageDialog(this, "Seleccione una fila del detalle para quitarla.",
					"Selección Requerida", JOptionPane.WARNING_MESSAGE);
			return;
		}
		prestamoEnCurso.getDetalles().remove(fila);
		actualizarTablaCarrito();
	}

	private void vaciarCarrito() {
		prestamoEnCurso = new Prestamo();
		actualizarTablaCarrito();
	}

	private void actualizarTablaCarrito() {
		modeloCarrito.setRowCount(0);
		for (DetallePrestamo det : prestamoEnCurso.getDetalles()) {
			Libro l = det.getLibro();
			modeloCarrito.addRow(new Object[] {
					l.getIdLibro(), l.getIsbn(), l.getTitulo(), l.getAutor(), det.getCantidad()
			});
		}
	}

	private void confirmarPrestamo() {
		try {
			Socio socio = (Socio) cboSocio.getSelectedItem();
			if (socio == null) {
				throw new IllegalArgumentException("Debe seleccionar un socio activo.");
			}
			LocalDate fPrestamo;
			LocalDate fPrevista;
			try {
				fPrestamo = LocalDate.parse(txtFechaPrestamo.getText().trim());
				fPrevista = LocalDate.parse(txtFechaPrevista.getText().trim());
			} catch (DateTimeParseException ex) {
				throw new IllegalArgumentException("Las fechas deben tener el formato AAAA-MM-DD (ejemplo: 2026-12-03).");
			}

			prestamoEnCurso.setSocio(socio);
			prestamoEnCurso.setFechaPrestamo(fPrestamo);
			prestamoEnCurso.setFechaDevolucionPrevista(fPrevista);

			sistema.registrarPrestamo(prestamoEnCurso);

			JOptionPane.showMessageDialog(this,
					"Préstamo #" + prestamoEnCurso.getIdPrestamo() + " registrado exitosamente para "
							+ socio.getNombreCompleto() + ".",
					"Préstamo Confirmado", JOptionPane.INFORMATION_MESSAGE);

			prestamoEnCurso = new Prestamo();
			txtFechaPrestamo.setText(LocalDate.now().toString());
			txtFechaPrevista.setText(LocalDate.now().plusDays(7).toString());
			actualizarTablaCarrito();
			refrescarDatos();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo registrar el préstamo",
					JOptionPane.WARNING_MESSAGE);
		}
	}

	private void verDetallePrestamo() {
		int fila = tablaHistorial.getSelectedRow();
		if (fila < 0 || fila >= historialActual.size()) {
			JOptionPane.showMessageDialog(this, "Seleccione un préstamo del historial para ver su detalle.",
					"Selección Requerida", JOptionPane.WARNING_MESSAGE);
			return;
		}
		Prestamo p = historialActual.get(fila);
		StringBuilder sb = new StringBuilder();
		sb.append("PRÉSTAMO #").append(p.getIdPrestamo()).append("\n");
		sb.append("Socio: ").append(p.getSocio().obtenerDatosSocio()).append("\n");
		sb.append("Fecha Préstamo: ").append(p.getFechaPrestamo()).append("\n");
		sb.append("Devolución Prevista: ").append(p.getFechaDevolucionPrevista()).append("\n");
		sb.append("Estado: ").append(p.getEstado()).append("\n\n");
		sb.append("LIBROS PRESTADOS:\n");
		for (DetallePrestamo d : p.getDetalles()) {
			sb.append(" • ").append(d.getLibro().getTitulo())
					.append(" (ISBN: ").append(d.getLibro().getIsbn())
					.append(") — Cantidad: ").append(d.getCantidad()).append("\n");
		}
		if (p.getDevolucion() != null) {
			sb.append("\nDEVOLUCIÓN REGISTRADA:\n");
			sb.append(" • Fecha entrega real: ").append(p.getDevolucion().getFechaEntregaReal()).append("\n");
			sb.append(" • Observaciones: ").append(p.getDevolucion().getObservaciones()).append("\n");
			if (p.getDevolucion().getMulta() != null) {
				sb.append(" • Multa: Bs. ").append(String.format("%.2f", p.getDevolucion().getMulta().getMontoTotal()))
						.append(" (").append(p.getDevolucion().getMulta().isPagada() ? "PAGADA" : "PENDIENTE").append(")\n");
			}
		}
		JOptionPane.showMessageDialog(this, sb.toString(), "Detalle del Préstamo #" + p.getIdPrestamo(),
				JOptionPane.INFORMATION_MESSAGE);
	}
}
