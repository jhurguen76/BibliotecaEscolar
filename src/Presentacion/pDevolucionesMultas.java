package Presentacion;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

import Logica.Devolucion;
import Logica.ICalculoMulta;
import Logica.Multa;
import Logica.MultaEstandar;
import Logica.MultaExonerada;
import Logica.Prestamo;
import Logica.SistemaBiblioteca;

public class pDevolucionesMultas extends JPanel {
	private static final long serialVersionUID = 1L;

	private final SistemaBiblioteca sistema;
	private List<Prestamo> prestamosActivos;

	private JTable tablaActivos;
	private DefaultTableModel modeloActivos;
	private JTextField txtFechaReal;
	private JTextField txtObservaciones;
	private JComboBox<String> cboEstrategia;
	private JTextField txtParametroMulta;
	private JLabel lblParametroMulta;
	private JLabel lblVistaPrevia;

	private JTable tablaMultas;
	private DefaultTableModel modeloMultas;

	public pDevolucionesMultas(SistemaBiblioteca sistema) {
		this.sistema = sistema;
		this.prestamosActivos = new ArrayList<>();

		setLayout(new BorderLayout(12, 12));
		setBackground(EstiloUI.FONDO_APP);
		setBorder(new EmptyBorder(16, 18, 16, 18));

		// === SECCIÓN SUPERIOR: DEVOLUCIONES ===
		JPanel panelDevoluciones = EstiloUI.crearTarjeta("Registro de Devoluciones (Préstamos Activos)");
		panelDevoluciones.setLayout(new BorderLayout(8, 8));

		String[] colsActivos = { "ID Préstamo", "Socio", "CI", "Fecha Préstamo", "Devolución Prevista", "Ejemplares", "Estado Plazo" };
		modeloActivos = new DefaultTableModel(colsActivos, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		tablaActivos = new JTable(modeloActivos);
		tablaActivos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		EstiloUI.estilizarTabla(tablaActivos);
		panelDevoluciones.add(new JScrollPane(tablaActivos), BorderLayout.CENTER);

		JPanel formDev = new JPanel(new BorderLayout(8, 8));
		formDev.setOpaque(false);

		JPanel campos = new JPanel(new GridBagLayout());
		campos.setOpaque(false);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 6, 5, 6);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		txtFechaReal = EstiloUI.crearCampoTexto(10);
		txtFechaReal.setText(LocalDate.now().toString());
		txtObservaciones = EstiloUI.crearCampoTexto(22);

		cboEstrategia = new JComboBox<>(new String[] { "Multa Estándar (por día)", "Multa Exonerada (justificada)" });
		cboEstrategia.setFont(EstiloUI.FUENTE_NORMAL);
		cboEstrategia.addActionListener(e -> actualizarCampoEstrategia());

		lblParametroMulta = EstiloUI.crearEtiqueta("Tarifa diaria (Bs.):");
		txtParametroMulta = EstiloUI.crearCampoTexto(16);
		txtParametroMulta.setText("2.00");

		lblVistaPrevia = new JLabel("Seleccione un préstamo activo y presione 'Calcular Retraso' para previsualizar.");
		lblVistaPrevia.setFont(EstiloUI.FUENTE_NEGRITA);
		lblVistaPrevia.setForeground(EstiloUI.AZUL_MEDIO);

		gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
		campos.add(EstiloUI.crearEtiqueta("Fecha Entrega Real (AAAA-MM-DD):"), gbc);
		gbc.gridx = 1; gbc.weightx = 0.25;
		campos.add(txtFechaReal, gbc);

		gbc.gridx = 2; gbc.weightx = 0;
		campos.add(EstiloUI.crearEtiqueta("Observaciones:"), gbc);
		gbc.gridx = 3; gbc.weightx = 0.45;
		campos.add(txtObservaciones, gbc);

		gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
		campos.add(EstiloUI.crearEtiqueta("Estrategia de Multa:"), gbc);
		gbc.gridx = 1; gbc.weightx = 0.25;
		campos.add(cboEstrategia, gbc);

		gbc.gridx = 2; gbc.weightx = 0;
		campos.add(lblParametroMulta, gbc);
		gbc.gridx = 3; gbc.weightx = 0.45;
		campos.add(txtParametroMulta, gbc);

		gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4; gbc.weightx = 1.0;
		campos.add(lblVistaPrevia, gbc);

		formDev.add(campos, BorderLayout.CENTER);

		// Botones estrictamente separados para Devolución
		JPanel accionesDev = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
		accionesDev.setOpaque(false);

		JButton btnLimpiarDev = EstiloUI.crearBoton("Limpiar Selección", EstiloUI.GRIS_ACCION,
				"Quitar la selección y restablecer los campos de devolución");
		btnLimpiarDev.addActionListener(e -> limpiarDevolucion());

		JButton btnCalcular = EstiloUI.crearBoton("Calcular Retraso", EstiloUI.AZUL_ACENTO,
				"Previsualizar días de retraso y multa antes de confirmar");
		btnCalcular.addActionListener(e -> calcularVistaPrevia());

		JButton btnConfirmarDev = EstiloUI.crearBoton("Confirmar Devolución", EstiloUI.VERDE_ACCION,
				"Registrar la devolución, reponer stock y guardar la multa si corresponde");
		btnConfirmarDev.addActionListener(e -> confirmarDevolucion());

		accionesDev.add(btnLimpiarDev);
		accionesDev.add(btnCalcular);
		accionesDev.add(btnConfirmarDev);
		formDev.add(accionesDev, BorderLayout.SOUTH);

		panelDevoluciones.add(formDev, BorderLayout.SOUTH);

		// === SECCIÓN INFERIOR: CONTROL DE MULTAS ===
		JPanel panelMultas = EstiloUI.crearTarjeta("Control y Cobro de Multas Generadas");
		panelMultas.setLayout(new BorderLayout(8, 8));

		JPanel accionesMultas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
		accionesMultas.setOpaque(false);

		JButton btnActualizarListas = EstiloUI.crearBoton("Actualizar Listas", EstiloUI.AZUL_MEDIO,
				"Recargar préstamos activos y listado de multas");
		btnActualizarListas.addActionListener(e -> refrescarDatos());

		JButton btnVerComprobante = EstiloUI.crearBoton("Ver Comprobante", EstiloUI.AZUL_ACENTO,
				"Mostrar el comprobante de texto generado por Multa.generarFormatoTexto()");
		btnVerComprobante.addActionListener(e -> verComprobanteMulta());

		JButton btnExportarMulta = EstiloUI.crearBoton("Exportar Comprobante TXT", EstiloUI.AMBAR_ACCION,
				"Guardar el comprobante de la multa seleccionada en un archivo .txt");
		btnExportarMulta.addActionListener(e -> exportarComprobanteMulta());

		JButton btnPagarMulta = EstiloUI.crearBoton("Registrar Pago", EstiloUI.VERDE_ACCION,
				"Marcar la multa seleccionada como PAGADA");
		btnPagarMulta.addActionListener(e -> registrarPagoMulta());

		accionesMultas.add(btnActualizarListas);
		accionesMultas.add(btnVerComprobante);
		accionesMultas.add(btnExportarMulta);
		accionesMultas.add(btnPagarMulta);
		panelMultas.add(accionesMultas, BorderLayout.NORTH);

		String[] colsMultas = { "ID Multa", "ID Préstamo", "Socio", "CI", "Fecha Entrega", "Días Retraso", "Tipo", "Detalle", "Monto", "Estado" };
		modeloMultas = new DefaultTableModel(colsMultas, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		tablaMultas = new JTable(modeloMultas);
		tablaMultas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		EstiloUI.estilizarTabla(tablaMultas);
		panelMultas.add(new JScrollPane(tablaMultas), BorderLayout.CENTER);

		JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelDevoluciones, panelMultas);
		split.setResizeWeight(0.54);
		split.setDividerSize(8);
		split.setBorder(null);
		add(split, BorderLayout.CENTER);
	}

	private void actualizarCampoEstrategia() {
		if (cboEstrategia.getSelectedIndex() == 0) {
			lblParametroMulta.setText("Tarifa diaria (Bs.):");
			txtParametroMulta.setText("2.00");
		} else {
			lblParametroMulta.setText("Motivo justificación:");
			txtParametroMulta.setText("Baja médica / autorización dirección");
		}
	}

	private ICalculoMulta construirEstrategia() {
		if (cboEstrategia.getSelectedIndex() == 0) {
			double tarifa;
			try {
				tarifa = Double.parseDouble(txtParametroMulta.getText().trim().replace(",", "."));
			} catch (NumberFormatException ex) {
				throw new IllegalArgumentException("La tarifa diaria debe ser un número válido (ejemplo: 2.00).");
			}
			return new MultaEstandar(tarifa);
		}
		return new MultaExonerada(txtParametroMulta.getText().trim());
	}

	public void refrescarDatos() {
		try {
			prestamosActivos = sistema.obtenerPrestamosActivos();
			modeloActivos.setRowCount(0);
			for (Prestamo p : prestamosActivos) {
				modeloActivos.addRow(new Object[] {
						p.getIdPrestamo(),
						p.getSocio().getNombreCompleto(),
						p.getSocio().getCi(),
						p.getFechaPrestamo(),
						p.getFechaDevolucionPrevista(),
						p.getTotalEjemplares(),
						p.estaVencido() ? "VENCIDO" : "EN PLAZO"
				});
			}

			List<String[]> multas = sistema.obtenerResumenMultasTabla();
			modeloMultas.setRowCount(0);
			for (String[] fila : multas) {
				modeloMultas.addRow(fila);
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error al cargar devoluciones y multas: " + ex.getMessage(),
					"Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void limpiarDevolucion() {
		tablaActivos.clearSelection();
		txtFechaReal.setText(LocalDate.now().toString());
		txtObservaciones.setText("");
		lblVistaPrevia.setText("Seleccione un préstamo activo y presione 'Calcular Retraso' para previsualizar.");
	}

	private void calcularVistaPrevia() {
		try {
			int fila = tablaActivos.getSelectedRow();
			if (fila < 0 || fila >= prestamosActivos.size()) {
				throw new IllegalArgumentException("Seleccione un préstamo activo de la tabla superior.");
			}
			Prestamo p = prestamosActivos.get(fila);
			LocalDate fechaReal = parsearFecha(txtFechaReal.getText().trim());
			Devolucion simulada = new Devolucion(0, fechaReal, txtObservaciones.getText().trim());
			int dias = simulada.calcularDiasRetraso(p.getFechaDevolucionPrevista());

			if (dias == 0) {
				lblVistaPrevia.setText("Préstamo #" + p.getIdPrestamo() + ": Sin retraso (0 días). No se generará multa.");
			} else {
				ICalculoMulta estrategia = construirEstrategia();
				double monto = estrategia.calcularMonto(dias);
				lblVistaPrevia.setText(String.format(
						"Préstamo #%d: %d día(s) de retraso | Estrategia: %s | Monto estimado: Bs. %.2f",
						p.getIdPrestamo(), dias, estrategia.toString(), monto));
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
		}
	}

	private void confirmarDevolucion() {
		try {
			int fila = tablaActivos.getSelectedRow();
			if (fila < 0 || fila >= prestamosActivos.size()) {
				throw new IllegalArgumentException("Seleccione un préstamo activo de la tabla superior para devolver.");
			}
			Prestamo p = prestamosActivos.get(fila);
			LocalDate fechaReal = parsearFecha(txtFechaReal.getText().trim());
			ICalculoMulta estrategia = construirEstrategia();

			Devolucion dev = sistema.procesarDevolucion(p, fechaReal, txtObservaciones.getText().trim(), estrategia);

			String mensaje = "Devolución registrada exitosamente para el Préstamo #" + p.getIdPrestamo()
					+ ".\nEl stock de los libros fue repuesto automáticamente.";
			if (dev.getMulta() != null) {
				mensaje += "\n\nSe generó la Multa #" + dev.getMulta().getIdMulta()
						+ " por " + dev.getMulta().getDiasRetraso() + " día(s) de retraso.\n"
						+ String.format("Monto total: Bs. %.2f (%s)",
								dev.getMulta().getMontoTotal(),
								dev.getMulta().isPagada() ? "EXONERADA / CERRADA" : "PENDIENTE DE PAGO");
			} else {
				mensaje += "\nEntrega dentro de plazo: sin multa.";
			}

			JOptionPane.showMessageDialog(this, mensaje, "Devolución Registrada", JOptionPane.INFORMATION_MESSAGE);
			limpiarDevolucion();
			refrescarDatos();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Error en Devolución", JOptionPane.WARNING_MESSAGE);
		}
	}

	private int obtenerIdMultaSeleccionada() {
		int fila = tablaMultas.getSelectedRow();
		if (fila < 0) {
			throw new IllegalArgumentException("Seleccione una multa de la tabla inferior.");
		}
		return Integer.parseInt(String.valueOf(modeloMultas.getValueAt(fila, 0)));
	}

	private void verComprobanteMulta() {
		try {
			int idMulta = obtenerIdMultaSeleccionada();
			Multa multa = sistema.buscarMultaPorId(idMulta);
			if (multa == null) {
				throw new IllegalArgumentException("No se encontró la multa seleccionada.");
			}
			JOptionPane.showMessageDialog(this, multa.generarFormatoTexto(),
					"Comprobante de Multa #" + idMulta, JOptionPane.INFORMATION_MESSAGE);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
		}
	}

	private void exportarComprobanteMulta() {
		try {
			int idMulta = obtenerIdMultaSeleccionada();
			Multa multa = sistema.buscarMultaPorId(idMulta);
			if (multa == null) {
				throw new IllegalArgumentException("No se encontró la multa seleccionada.");
			}
			JFileChooser chooser = new JFileChooser();
			chooser.setDialogTitle("Guardar Comprobante de Multa");
			chooser.setSelectedFile(new File("comprobante_multa_" + idMulta + ".txt"));
			chooser.setFileFilter(new FileNameExtensionFilter("Archivos de texto (*.txt)", "txt"));
			if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
				String ruta = chooser.getSelectedFile().getAbsolutePath();
				if (!ruta.toLowerCase().endsWith(".txt")) {
					ruta += ".txt";
				}
				sistema.exportarReporteTexto(multa, ruta);
				JOptionPane.showMessageDialog(this, "Comprobante exportado en:\n" + ruta,
						"Exportación Exitosa", JOptionPane.INFORMATION_MESSAGE);
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al Exportar", JOptionPane.WARNING_MESSAGE);
		}
	}

	private void registrarPagoMulta() {
		try {
			int idMulta = obtenerIdMultaSeleccionada();
			int conf = JOptionPane.showConfirmDialog(this,
					"¿Confirmar el pago total de la Multa #" + idMulta + "?",
					"Confirmar Pago", JOptionPane.YES_NO_OPTION);
			if (conf == JOptionPane.YES_OPTION) {
				sistema.pagarMulta(idMulta);
				JOptionPane.showMessageDialog(this, "Pago registrado correctamente para la Multa #" + idMulta + ".",
						"Pago Exitoso", JOptionPane.INFORMATION_MESSAGE);
				refrescarDatos();
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Aviso de Pago", JOptionPane.WARNING_MESSAGE);
		}
	}

	private LocalDate parsearFecha(String texto) {
		try {
			return LocalDate.parse(texto);
		} catch (DateTimeParseException ex) {
			throw new IllegalArgumentException("Formato de fecha inválido. Use AAAA-MM-DD (ejemplo: 2026-12-03).");
		}
	}
}
