package Presentacion;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import Logica.Libro;
import Logica.Multa;
import Logica.Prestamo;
import Logica.SistemaBiblioteca;
import Logica.Socio;

public class pDashboard extends JPanel {
	private static final long serialVersionUID = 1L;

	private final SistemaBiblioteca sistema;
	private JLabel lblTotalLibros;
	private JLabel lblTotalEjemplares;
	private JLabel lblSociosActivos;
	private JLabel lblPrestamosActivos;
	private JLabel lblPrestamosVencidos;
	private JLabel lblMultasPendientes;
	private JTable tablaVencidos;
	private DefaultTableModel modeloVencidos;

	public pDashboard(SistemaBiblioteca sistema) {
		this.sistema = sistema;
		setLayout(new BorderLayout(14, 14));
		setBackground(EstiloUI.FONDO_APP);
		setBorder(new EmptyBorder(16, 18, 16, 18));

		JPanel panelSuperior = new JPanel(new BorderLayout());
		panelSuperior.setOpaque(false);

		JLabel lblBienvenida = new JLabel("Resumen General de la Biblioteca Escolar");
		lblBienvenida.setFont(EstiloUI.FUENTE_TITULO);
		lblBienvenida.setForeground(EstiloUI.AZUL_OSCURO);
		panelSuperior.add(lblBienvenida, BorderLayout.WEST);

		JButton btnActualizar = EstiloUI.crearBoton("Actualizar Resumen", EstiloUI.AZUL_ACENTO,
				"Recargar indicadores y alertas desde la base de datos");
		btnActualizar.addActionListener(e -> refrescarDatos());
		JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		panelBtn.setOpaque(false);
		panelBtn.add(btnActualizar);
		panelSuperior.add(panelBtn, BorderLayout.EAST);

		add(panelSuperior, BorderLayout.NORTH);

		JPanel centro = new JPanel(new BorderLayout(14, 14));
		centro.setOpaque(false);

		JPanel gridKpi = new JPanel(new GridLayout(2, 3, 14, 14));
		gridKpi.setOpaque(false);

		lblTotalLibros = new JLabel("0", SwingConstants.CENTER);
		lblTotalEjemplares = new JLabel("0", SwingConstants.CENTER);
		lblSociosActivos = new JLabel("0", SwingConstants.CENTER);
		lblPrestamosActivos = new JLabel("0", SwingConstants.CENTER);
		lblPrestamosVencidos = new JLabel("0", SwingConstants.CENTER);
		lblMultasPendientes = new JLabel("0", SwingConstants.CENTER);

		gridKpi.add(crearTarjetaKPI("Títulos en Catálogo", lblTotalLibros, EstiloUI.AZUL_MEDIO));
		gridKpi.add(crearTarjetaKPI("Ejemplares Disponibles", lblTotalEjemplares, EstiloUI.VERDE_ACCION));
		gridKpi.add(crearTarjetaKPI("Socios Activos", lblSociosActivos, EstiloUI.AZUL_ACENTO));
		gridKpi.add(crearTarjetaKPI("Préstamos Activos", lblPrestamosActivos, new Color(14, 116, 144)));
		gridKpi.add(crearTarjetaKPI("Préstamos Vencidos", lblPrestamosVencidos, EstiloUI.ROJO_ACCION));
		gridKpi.add(crearTarjetaKPI("Multas Pendientes", lblMultasPendientes, EstiloUI.AMBAR_ACCION));

		centro.add(gridKpi, BorderLayout.NORTH);

		JPanel tarjetaAlertas = EstiloUI.crearTarjeta("Alertas de Préstamos Activos y Vencidos");
		tarjetaAlertas.setLayout(new BorderLayout(8, 8));

		String[] cols = { "ID Préstamo", "Socio", "CI", "Fecha Préstamo", "Devolución Prevista", "Ejemplares", "Situación" };
		modeloVencidos = new DefaultTableModel(cols, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		tablaVencidos = new JTable(modeloVencidos);
		EstiloUI.estilizarTabla(tablaVencidos);
		tarjetaAlertas.add(new JScrollPane(tablaVencidos), BorderLayout.CENTER);

		centro.add(tarjetaAlertas, BorderLayout.CENTER);
		add(centro, BorderLayout.CENTER);
	}

	private JPanel crearTarjetaKPI(String titulo, JLabel lblValor, Color colorBanda) {
		JPanel card = EstiloUI.crearTarjeta(null);
		card.setLayout(new BorderLayout(6, 6));

		JPanel banda = new JPanel();
		banda.setBackground(colorBanda);
		banda.setPreferredSize(new java.awt.Dimension(6, 50));
		card.add(banda, BorderLayout.WEST);

		JPanel cuerpo = new JPanel(new BorderLayout(4, 4));
		cuerpo.setOpaque(false);
		cuerpo.setBorder(new EmptyBorder(4, 8, 4, 4));

		JLabel lblTit = new JLabel(titulo);
		lblTit.setFont(EstiloUI.FUENTE_NEGRITA);
		lblTit.setForeground(EstiloUI.TEXTO_SECUNDARIO);

		lblValor.setFont(new Font("Segoe UI", Font.BOLD, 28));
		lblValor.setForeground(colorBanda);
		lblValor.setHorizontalAlignment(SwingConstants.LEFT);

		cuerpo.add(lblTit, BorderLayout.NORTH);
		cuerpo.add(lblValor, BorderLayout.CENTER);
		card.add(cuerpo, BorderLayout.CENTER);
		return card;
	}

	public void refrescarDatos() {
		try {
			sistema.cargarTodoDesdeBD();
			List<Libro> libros = sistema.getCatalogoLibros();
			List<Socio> socios = sistema.getListaSocios();
			List<Prestamo> prestamos = sistema.getHistorialPrestamos();
			List<Multa> multas = sistema.obtenerTodasLasMultas();

			int totalEjemplares = 0;
			for (Libro l : libros) {
				totalEjemplares += l.getStockDisponible();
			}

			int sociosActivos = 0;
			for (Socio s : socios) {
				if (s.isEstadoActivo()) {
					sociosActivos++;
				}
			}

			int prestamosActivos = 0;
			int prestamosVencidos = 0;
			modeloVencidos.setRowCount(0);
			for (Prestamo p : prestamos) {
				if ("ACTIVO".equalsIgnoreCase(p.getEstado())) {
					prestamosActivos++;
					boolean vencido = p.estaVencido();
					if (vencido) {
						prestamosVencidos++;
					}
					modeloVencidos.addRow(new Object[] {
							p.getIdPrestamo(),
							p.getSocio() != null ? p.getSocio().getNombreCompleto() : "",
							p.getSocio() != null ? p.getSocio().getCi() : "",
							p.getFechaPrestamo(),
							p.getFechaDevolucionPrevista(),
							p.getTotalEjemplares(),
							vencido ? "VENCIDO (ATRASO)" : "EN PLAZO"
					});
				}
			}

			int multasPendientes = 0;
			for (Multa m : multas) {
				if (!m.isPagada()) {
					multasPendientes++;
				}
			}

			lblTotalLibros.setText(String.valueOf(libros.size()));
			lblTotalEjemplares.setText(String.valueOf(totalEjemplares));
			lblSociosActivos.setText(String.valueOf(sociosActivos));
			lblPrestamosActivos.setText(String.valueOf(prestamosActivos));
			lblPrestamosVencidos.setText(String.valueOf(prestamosVencidos));
			lblMultasPendientes.setText(String.valueOf(multasPendientes));
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this,
					"No se pudo conectar con MySQL para cargar el resumen.\nVerifique que XAMPP/MySQL esté iniciado y la base \'db_biblioteca_escolar\' creada.\n\nDetalle: "
							+ ex.getMessage(),
					"Error de Conexión", JOptionPane.WARNING_MESSAGE);
		}
	}
}
