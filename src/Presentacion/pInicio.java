package Presentacion;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

import Logica.SistemaBiblioteca;

public class pInicio extends JFrame {
	private static final long serialVersionUID = 1L;

	private final SistemaBiblioteca sistema;
	private CardLayout cardLayout;
	private JPanel panelContenido;

	private pDashboard vistaDashboard;
	private pLibros vistaLibros;
	private pSocios vistaSocios;
	private pPrestamos vistaPrestamos;
	private pDevolucionesMultas vistaDevoluciones;
	private pReportes vistaReportes;

	private JLabel lblModuloActual;
	private JLabel lblEstadoBD;
	private JLabel lblReloj;

	private JButton btnMenuDashboard;
	private JButton btnMenuLibros;
	private JButton btnMenuSocios;
	private JButton btnMenuPrestamos;
	private JButton btnMenuDevoluciones;
	private JButton btnMenuReportes;

	public static void main(String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			} catch (Exception ignored) {
			}
			pInicio frame = new pInicio();
			frame.setVisible(true);
		});
	}

	public pInicio() {
		this.sistema = new SistemaBiblioteca("Biblioteca Escolar UCB");

		setTitle("Sistema de Gestión de Biblioteca Escolar - Programación II");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setMinimumSize(new Dimension(1120, 720));
		setSize(1220, 760);
		setLocationRelativeTo(null);

		JPanel contenedorPrincipal = new JPanel(new BorderLayout());
		contenedorPrincipal.setBackground(EstiloUI.FONDO_APP);
		setContentPane(contenedorPrincipal);

		// === BARRA LATERAL DE NAVEGACIÓN ===
		JPanel sidebar = new JPanel();
		sidebar.setBackground(EstiloUI.AZUL_OSCURO);
		sidebar.setPreferredSize(new Dimension(235, 720));
		sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
		sidebar.setBorder(new EmptyBorder(18, 12, 16, 12));

		JLabel lblMarca = new JLabel("BIBLIOTECA ESCOLAR");
		lblMarca.setFont(new Font("Segoe UI", Font.BOLD, 17));
		lblMarca.setForeground(Color.WHITE);
		lblMarca.setBorder(new EmptyBorder(0, 10, 2, 10));
		sidebar.add(lblMarca);

		JLabel lblSubMarca = new JLabel("Gestión Bibliográfica UCB");
		lblSubMarca.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		lblSubMarca.setForeground(new Color(186, 210, 238));
		lblSubMarca.setBorder(new EmptyBorder(0, 10, 18, 10));
		sidebar.add(lblSubMarca);

		btnMenuDashboard = EstiloUI.crearBotonMenu("  Panel Principal");
		btnMenuLibros = EstiloUI.crearBotonMenu("  Catálogo de Libros");
		btnMenuSocios = EstiloUI.crearBotonMenu("  Gestión de Socios");
		btnMenuPrestamos = EstiloUI.crearBotonMenu("  Préstamos");
		btnMenuDevoluciones = EstiloUI.crearBotonMenu("  Devoluciones y Multas");
		btnMenuReportes = EstiloUI.crearBotonMenu("  Reportes y Respaldos");

		btnMenuDashboard.addActionListener(e -> mostrarModulo("DASHBOARD", "Panel Principal", btnMenuDashboard));
		btnMenuLibros.addActionListener(e -> mostrarModulo("LIBROS", "Catálogo de Libros", btnMenuLibros));
		btnMenuSocios.addActionListener(e -> mostrarModulo("SOCIOS", "Gestión de Socios (Estudiantes y Docentes)", btnMenuSocios));
		btnMenuPrestamos.addActionListener(e -> mostrarModulo("PRESTAMOS", "Registro e Historial de Préstamos", btnMenuPrestamos));
		btnMenuDevoluciones.addActionListener(e -> mostrarModulo("DEVOLUCIONES", "Devoluciones y Control de Multas", btnMenuDevoluciones));
		btnMenuReportes.addActionListener(e -> mostrarModulo("REPORTES", "Reportes y Respaldos de Información", btnMenuReportes));

		sidebar.add(btnMenuDashboard);
		sidebar.add(Box.createVerticalStrut(6));
		sidebar.add(btnMenuLibros);
		sidebar.add(Box.createVerticalStrut(6));
		sidebar.add(btnMenuSocios);
		sidebar.add(Box.createVerticalStrut(6));
		sidebar.add(btnMenuPrestamos);
		sidebar.add(Box.createVerticalStrut(6));
		sidebar.add(btnMenuDevoluciones);
		sidebar.add(Box.createVerticalStrut(6));
		sidebar.add(btnMenuReportes);

		sidebar.add(Box.createVerticalGlue());

		JButton btnProbarBD = EstiloUI.crearBoton("Probar Conexión BD", EstiloUI.AZUL_ACENTO,
				"Verificar conectividad activa con MySQL");
		btnProbarBD.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
		btnProbarBD.addActionListener(e -> verificarConexionConMensaje());
		sidebar.add(btnProbarBD);
		sidebar.add(Box.createVerticalStrut(8));

		JButton btnSalir = EstiloUI.crearBoton("Salir del Sistema", EstiloUI.ROJO_ACCION,
				"Cerrar la aplicación de forma segura");
		btnSalir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
		btnSalir.addActionListener(e -> {
			int conf = JOptionPane.showConfirmDialog(this, "¿Desea cerrar el Sistema de Biblioteca Escolar?",
					"Salir", JOptionPane.YES_NO_OPTION);
			if (conf == JOptionPane.YES_OPTION) {
				dispose();
				System.exit(0);
			}
		});
		sidebar.add(btnSalir);

		contenedorPrincipal.add(sidebar, BorderLayout.WEST);

		// === ÁREA DERECHA: CABECERA + CONTENIDO + BARRA DE ESTADO ===
		JPanel areaDerecha = new JPanel(new BorderLayout());
		areaDerecha.setBackground(EstiloUI.FONDO_APP);

		JPanel cabecera = new JPanel(new BorderLayout());
		cabecera.setBackground(EstiloUI.BLANCO);
		cabecera.setBorder(new MatteBorder(0, 0, 1, 0, EstiloUI.BORDE_SUAVE));
		cabecera.setPreferredSize(new Dimension(800, 56));

		lblModuloActual = new JLabel("Panel Principal");
		lblModuloActual.setFont(EstiloUI.FUENTE_TITULO);
		lblModuloActual.setForeground(EstiloUI.AZUL_OSCURO);
		lblModuloActual.setBorder(new EmptyBorder(0, 20, 0, 10));
		cabecera.add(lblModuloActual, BorderLayout.WEST);

		JPanel estadoDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 15));
		estadoDerecha.setOpaque(false);
		lblEstadoBD = new JLabel("MySQL: Verificando...");
		lblEstadoBD.setFont(EstiloUI.FUENTE_NEGRITA);
		lblReloj = new JLabel("");
		lblReloj.setFont(EstiloUI.FUENTE_NORMAL);
		lblReloj.setForeground(EstiloUI.TEXTO_SECUNDARIO);
		estadoDerecha.add(lblEstadoBD);
		estadoDerecha.add(lblReloj);
		cabecera.add(estadoDerecha, BorderLayout.EAST);

		areaDerecha.add(cabecera, BorderLayout.NORTH);

		// Vistas de módulos
		cardLayout = new CardLayout();
		panelContenido = new JPanel(cardLayout);
		panelContenido.setBackground(EstiloUI.FONDO_APP);

		vistaDashboard = new pDashboard(sistema);
		vistaLibros = new pLibros(sistema);
		vistaSocios = new pSocios(sistema);
		vistaPrestamos = new pPrestamos(sistema);
		vistaDevoluciones = new pDevolucionesMultas(sistema);
		vistaReportes = new pReportes(sistema);

		panelContenido.add(vistaDashboard, "DASHBOARD");
		panelContenido.add(vistaLibros, "LIBROS");
		panelContenido.add(vistaSocios, "SOCIOS");
		panelContenido.add(vistaPrestamos, "PRESTAMOS");
		panelContenido.add(vistaDevoluciones, "DEVOLUCIONES");
		panelContenido.add(vistaReportes, "REPORTES");

		areaDerecha.add(panelContenido, BorderLayout.CENTER);

		JPanel pie = new JPanel(new BorderLayout());
		pie.setBackground(EstiloUI.BLANCO);
		pie.setBorder(new MatteBorder(1, 0, 0, 0, EstiloUI.BORDE_SUAVE));
		JLabel lblCreditos = new JLabel("  UCB - Programación II (2026) | Chanez Aranibar Jhurguen Carlos & Cortez Peña Jhair Anderson");
		lblCreditos.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		lblCreditos.setForeground(EstiloUI.TEXTO_SECUNDARIO);
		lblCreditos.setBorder(new EmptyBorder(6, 12, 6, 12));
		pie.add(lblCreditos, BorderLayout.WEST);
		areaDerecha.add(pie, BorderLayout.SOUTH);

		contenedorPrincipal.add(areaDerecha, BorderLayout.CENTER);

		iniciarReloj();
		actualizarIndicadorBD();
		mostrarModulo("DASHBOARD", "Panel Principal", btnMenuDashboard);
	}

	private void iniciarReloj() {
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm:ss");
		lblReloj.setText(LocalDateTime.now().format(fmt));
		Timer timer = new Timer(1000, e -> lblReloj.setText(LocalDateTime.now().format(fmt)));
		timer.start();
	}

	private void actualizarIndicadorBD() {
		boolean ok = sistema.probarConexionBD();
		if (ok) {
			lblEstadoBD.setText("MySQL: Conectado");
			lblEstadoBD.setForeground(EstiloUI.VERDE_ACCION);
		} else {
			lblEstadoBD.setText("MySQL: Sin conexión");
			lblEstadoBD.setForeground(EstiloUI.ROJO_ACCION);
		}
	}

	private void verificarConexionConMensaje() {
		actualizarIndicadorBD();
		if (sistema.probarConexionBD()) {
			JOptionPane.showMessageDialog(this,
					"Conexión exitosa con la base de datos 'db_biblioteca_escolar' en MySQL.",
					"Conexión MySQL", JOptionPane.INFORMATION_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(this,
					"No se pudo establecer conexión con MySQL.\nVerifique que el servidor MySQL (XAMPP) esté encendido y que el script sql/db_biblioteca_escolar.sql haya sido ejecutado.",
					"Error de Conexión MySQL", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void resaltarBotonMenu(JButton activo) {
		JButton[] botones = {
				btnMenuDashboard, btnMenuLibros, btnMenuSocios,
				btnMenuPrestamos, btnMenuDevoluciones, btnMenuReportes
		};
		for (JButton b : botones) {
			b.setBackground(b == activo ? EstiloUI.AZUL_MEDIO : EstiloUI.AZUL_OSCURO);
		}
	}

	private void mostrarModulo(String clave, String titulo, JButton botonActivo) {
		lblModuloActual.setText(titulo);
		resaltarBotonMenu(botonActivo);
		cardLayout.show(panelContenido, clave);
		actualizarIndicadorBD();

		switch (clave) {
		case "DASHBOARD":
			vistaDashboard.refrescarDatos();
			break;
		case "LIBROS":
			vistaLibros.refrescarDatos();
			break;
		case "SOCIOS":
			vistaSocios.refrescarDatos();
			break;
		case "PRESTAMOS":
			vistaPrestamos.refrescarDatos();
			break;
		case "DEVOLUCIONES":
			vistaDevoluciones.refrescarDatos();
			break;
		case "REPORTES":
			vistaReportes.refrescarDatos();
			break;
		default:
			break;
		}
	}
}
