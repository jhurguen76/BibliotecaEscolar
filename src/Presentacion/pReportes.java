package Presentacion;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

import Logica.Libro;
import Logica.ReporteLibrosSolicitados;
import Logica.SistemaBiblioteca;

public class pReportes extends JPanel {
	private static final long serialVersionUID = 1L;

	private final SistemaBiblioteca sistema;
	private ReporteLibrosSolicitados reporteActual;

	private JTextField txtFechaInicio;
	private JTextField txtFechaFin;
	private JTable tablaRanking;
	private DefaultTableModel modeloRanking;
	private JTextArea txtVistaTexto;

	public pReportes(SistemaBiblioteca sistema) {
		this.sistema = sistema;
		setLayout(new BorderLayout(12, 12));
		setBackground(EstiloUI.FONDO_APP);
		setBorder(new EmptyBorder(16, 18, 16, 18));

		// === CONTROLES DE REPORTE Y PERSISTENCIA EN ARCHIVOS ===
		JPanel panelControles = EstiloUI.crearTarjeta("Generación de Reportes y Respaldos");
		panelControles.setLayout(new BorderLayout(8, 8));

		JPanel filaFechas = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
		filaFechas.setOpaque(false);

		txtFechaInicio = EstiloUI.crearCampoTexto(10);
		txtFechaInicio.setText(LocalDate.now().minusMonths(6).toString());
		txtFechaFin = EstiloUI.crearCampoTexto(10);
		txtFechaFin.setText(LocalDate.now().toString());

		filaFechas.add(EstiloUI.crearEtiqueta("Fecha Inicio (AAAA-MM-DD):"));
		filaFechas.add(txtFechaInicio);
		filaFechas.add(EstiloUI.crearEtiqueta("Fecha Fin (AAAA-MM-DD):"));
		filaFechas.add(txtFechaFin);

		JButton btnGenerarRanking = EstiloUI.crearBoton("Generar Ranking", EstiloUI.VERDE_ACCION,
				"Calcular el ranking de libros más solicitados en el periodo");
		btnGenerarRanking.addActionListener(e -> generarRanking());
		filaFechas.add(btnGenerarRanking);

		JButton btnExportarTxt = EstiloUI.crearBoton("Exportar Reporte TXT", EstiloUI.AZUL_ACENTO,
				"Exportar el reporte actual a un archivo de texto (.txt)");
		btnExportarTxt.addActionListener(e -> exportarReporteTxt());
		filaFechas.add(btnExportarTxt);

		panelControles.add(filaFechas, BorderLayout.NORTH);

		JPanel filaRespaldos = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
		filaRespaldos.setOpaque(false);

		JButton btnGuardarBinario = EstiloUI.crearBoton("Guardar Respaldo Binario (.dat)", EstiloUI.AZUL_MEDIO,
				"Exportar una copia binaria serializada de libros, socios y préstamos");
		btnGuardarBinario.addActionListener(e -> guardarRespaldoBinario());

		JButton btnLeerBinario = EstiloUI.crearBoton("Leer Respaldo Binario (.dat)", EstiloUI.AMBAR_ACCION,
				"Abrir e inspeccionar un archivo de respaldo binario previamente guardado");
		btnLeerBinario.addActionListener(e -> leerRespaldoBinario());

		JButton btnVerLog = EstiloUI.crearBoton("Ver Log de Eventos", EstiloUI.GRIS_ACCION,
				"Mostrar el historial técnico registrado en biblioteca_log.txt");
		btnVerLog.addActionListener(e -> verLogEventos());

		filaRespaldos.add(btnGuardarBinario);
		filaRespaldos.add(btnLeerBinario);
		filaRespaldos.add(btnVerLog);
		panelControles.add(filaRespaldos, BorderLayout.SOUTH);

		add(panelControles, BorderLayout.NORTH);

		// === TABLA DE RANKING Y PREVISUALIZACIÓN DE TEXTO ===
		JPanel panelTabla = EstiloUI.crearTarjeta("Ranking de Libros Más Solicitados");
		panelTabla.setLayout(new BorderLayout());
		String[] cols = { "Posición", "ISBN", "Título", "Autor", "Categoría", "Ejemplares Solicitados" };
		modeloRanking = new DefaultTableModel(cols, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		tablaRanking = new JTable(modeloRanking);
		EstiloUI.estilizarTabla(tablaRanking);
		panelTabla.add(new JScrollPane(tablaRanking), BorderLayout.CENTER);

		JPanel panelTexto = EstiloUI.crearTarjeta("Vista Previa en Texto Plano (IReportable / Respaldo / Log)");
		panelTexto.setLayout(new BorderLayout());
		txtVistaTexto = new JTextArea();
		txtVistaTexto.setEditable(false);
		txtVistaTexto.setFont(EstiloUI.FUENTE_MONO);
		txtVistaTexto.setBorder(new EmptyBorder(8, 10, 8, 10));
		panelTexto.add(new JScrollPane(txtVistaTexto), BorderLayout.CENTER);

		JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelTabla, panelTexto);
		split.setResizeWeight(0.45);
		split.setDividerSize(8);
		split.setBorder(null);
		add(split, BorderLayout.CENTER);
	}

	public void refrescarDatos() {
		generarRanking();
	}

	private void generarRanking() {
		try {
			LocalDate inicio;
			LocalDate fin;
			try {
				inicio = LocalDate.parse(txtFechaInicio.getText().trim());
				fin = LocalDate.parse(txtFechaFin.getText().trim());
			} catch (DateTimeParseException ex) {
				throw new IllegalArgumentException("Las fechas deben ingresarse en formato AAAA-MM-DD.");
			}

			reporteActual = sistema.generarReporteMasSolicitados(inicio, fin);
			modeloRanking.setRowCount(0);
			List<Libro> libros = reporteActual.getLibrosRanking();
			List<Integer> cantidades = reporteActual.getCantidadesRanking();
			for (int i = 0; i < libros.size(); i++) {
				Libro l = libros.get(i);
				modeloRanking.addRow(new Object[] {
						(i + 1), l.getIsbn(), l.getTitulo(), l.getAutor(), l.getCategoria(), cantidades.get(i)
				});
			}
			txtVistaTexto.setText(reporteActual.generarFormatoTexto());
			txtVistaTexto.setCaretPosition(0);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al Generar Reporte",
					JOptionPane.WARNING_MESSAGE);
		}
	}

	private void exportarReporteTxt() {
		try {
			if (reporteActual == null) {
				throw new IllegalArgumentException("Primero genere el ranking antes de exportarlo.");
			}
			JFileChooser chooser = new JFileChooser();
			chooser.setDialogTitle("Exportar Reporte de Libros Más Solicitados");
			chooser.setSelectedFile(new File("reporte_libros_mas_solicitados.txt"));
			chooser.setFileFilter(new FileNameExtensionFilter("Archivos de texto (*.txt)", "txt"));
			if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
				String ruta = chooser.getSelectedFile().getAbsolutePath();
				if (!ruta.toLowerCase().endsWith(".txt")) {
					ruta += ".txt";
				}
				sistema.exportarReporteTexto(reporteActual, ruta);
				JOptionPane.showMessageDialog(this, "Reporte exportado correctamente en:\n" + ruta,
						"Exportación Exitosa", JOptionPane.INFORMATION_MESSAGE);
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al Exportar", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void guardarRespaldoBinario() {
		try {
			JFileChooser chooser = new JFileChooser();
			chooser.setDialogTitle("Guardar Respaldo Binario de la Biblioteca");
			chooser.setSelectedFile(new File("respaldo_biblioteca.dat"));
			chooser.setFileFilter(new FileNameExtensionFilter("Archivos binarios (*.dat)", "dat"));
			if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
				String ruta = chooser.getSelectedFile().getAbsolutePath();
				if (!ruta.toLowerCase().endsWith(".dat")) {
					ruta += ".dat";
				}
				sistema.guardarRespaldoBinario(ruta);
				JOptionPane.showMessageDialog(this, "Respaldo binario guardado exitosamente en:\n" + ruta,
						"Respaldo Creado", JOptionPane.INFORMATION_MESSAGE);
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Respaldo", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void leerRespaldoBinario() {
		try {
			JFileChooser chooser = new JFileChooser();
			chooser.setDialogTitle("Seleccionar Archivo de Respaldo Binario");
			chooser.setFileFilter(new FileNameExtensionFilter("Archivos binarios (*.dat)", "dat"));
			if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
				String resumen = sistema.leerResumenRespaldoBinario(chooser.getSelectedFile().getAbsolutePath());
				txtVistaTexto.setText(resumen);
				txtVistaTexto.setCaretPosition(0);
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Lectura", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void verLogEventos() {
		txtVistaTexto.setText(sistema.leerLogEventos());
		txtVistaTexto.setCaretPosition(0);
	}
}
