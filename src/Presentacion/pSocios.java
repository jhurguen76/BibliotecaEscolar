package Presentacion;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import Logica.Docente;
import Logica.Estudiante;
import Logica.SistemaBiblioteca;
import Logica.Socio;

public class pSocios extends JPanel {
	private static final long serialVersionUID = 1L;

	private final SistemaBiblioteca sistema;
	private int idSocioSeleccionado = 0;
	private boolean estadoSocioSeleccionado = true;

	private JComboBox<String> cboTipoSocio;
	private JTextField txtCi;
	private JTextField txtNombre;
	private JTextField txtTelefono;

	// Campos Estudiante
	private JTextField txtRude;
	private JTextField txtCurso;
	private JTextField txtParalelo;

	// Campos Docente
	private JTextField txtItem;
	private JTextField txtEspecialidad;

	private CardLayout cardEspecificos;
	private JPanel panelEspecificos;

	private JTextField txtBuscar;
	private JTable tablaSocios;
	private DefaultTableModel modeloTabla;
	private List<Socio> sociosActuales;

	public pSocios(SistemaBiblioteca sistema) {
		this.sistema = sistema;
		setLayout(new BorderLayout(14, 14));
		setBackground(EstiloUI.FONDO_APP);
		setBorder(new EmptyBorder(16, 18, 16, 18));

		// === FORMULARIO DE SOCIO ===
		JPanel panelForm = EstiloUI.crearTarjeta("Datos del Socio (Estudiante / Docente)");
		panelForm.setLayout(new BorderLayout(8, 8));

		JPanel camposComunes = new JPanel(new GridBagLayout());
		camposComunes.setOpaque(false);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 8, 5, 8);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		cboTipoSocio = new JComboBox<>(new String[] { "ESTUDIANTE", "DOCENTE" });
		cboTipoSocio.setFont(EstiloUI.FUENTE_NORMAL);
		cboTipoSocio.addActionListener(e -> cambiarPanelEspecifico());

		txtCi = EstiloUI.crearCampoTexto(14);
		txtNombre = EstiloUI.crearCampoTexto(24);
		txtTelefono = EstiloUI.crearCampoTexto(14);

		gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
		camposComunes.add(EstiloUI.crearEtiqueta("Tipo de Socio *:"), gbc);
		gbc.gridx = 1; gbc.weightx = 0.35;
		camposComunes.add(cboTipoSocio, gbc);

		gbc.gridx = 2; gbc.weightx = 0;
		camposComunes.add(EstiloUI.crearEtiqueta("CI *:"), gbc);
		gbc.gridx = 3; gbc.weightx = 0.35;
		camposComunes.add(txtCi, gbc);

		gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
		camposComunes.add(EstiloUI.crearEtiqueta("Nombre Completo *:"), gbc);
		gbc.gridx = 1; gbc.weightx = 0.35;
		camposComunes.add(txtNombre, gbc);

		gbc.gridx = 2; gbc.weightx = 0;
		camposComunes.add(EstiloUI.crearEtiqueta("Teléfono:"), gbc);
		gbc.gridx = 3; gbc.weightx = 0.35;
		camposComunes.add(txtTelefono, gbc);

		// Sub-paneles específicos con CardLayout
		cardEspecificos = new CardLayout();
		panelEspecificos = new JPanel(cardEspecificos);
		panelEspecificos.setOpaque(false);

		JPanel panelEstudiante = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
		panelEstudiante.setOpaque(false);
		txtRude = EstiloUI.crearCampoTexto(16);
		txtCurso = EstiloUI.crearCampoTexto(14);
		txtParalelo = EstiloUI.crearCampoTexto(6);
		panelEstudiante.add(EstiloUI.crearEtiqueta("RUDE *:"));
		panelEstudiante.add(txtRude);
		panelEstudiante.add(EstiloUI.crearEtiqueta("Curso *:"));
		panelEstudiante.add(txtCurso);
		panelEstudiante.add(EstiloUI.crearEtiqueta("Paralelo *:"));
		panelEstudiante.add(txtParalelo);

		JPanel panelDocente = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
		panelDocente.setOpaque(false);
		txtItem = EstiloUI.crearCampoTexto(14);
		txtEspecialidad = EstiloUI.crearCampoTexto(24);
		panelDocente.add(EstiloUI.crearEtiqueta("Ítem *:"));
		panelDocente.add(txtItem);
		panelDocente.add(EstiloUI.crearEtiqueta("Especialidad *:"));
		panelDocente.add(txtEspecialidad);

		panelEspecificos.add(panelEstudiante, "ESTUDIANTE");
		panelEspecificos.add(panelDocente, "DOCENTE");

		JPanel contenedorCampos = new JPanel(new BorderLayout(4, 4));
		contenedorCampos.setOpaque(false);
		contenedorCampos.add(camposComunes, BorderLayout.NORTH);
		contenedorCampos.add(panelEspecificos, BorderLayout.CENTER);
		panelForm.add(contenedorCampos, BorderLayout.CENTER);

		// Botones estrictamente separados
		JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
		panelAcciones.setOpaque(false);

		JButton btnLimpiar = EstiloUI.crearBoton("Limpiar Campos", EstiloUI.GRIS_ACCION,
				"Vaciar los campos y quitar la selección actual");
		btnLimpiar.addActionListener(e -> limpiarFormulario());

		JButton btnVerFicha = EstiloUI.crearBoton("Ver Ficha Completa", EstiloUI.AZUL_MEDIO,
				"Mostrar la ficha completa generada por Socio.obtenerDatosSocio()");
		btnVerFicha.addActionListener(e -> verFichaSocio());

		JButton btnRegistrar = EstiloUI.crearBoton("Registrar Nuevo", EstiloUI.VERDE_ACCION,
				"Guardar un nuevo socio en la base de datos");
		btnRegistrar.addActionListener(e -> registrarSocio());

		JButton btnActualizar = EstiloUI.crearBoton("Guardar Cambios", EstiloUI.AMBAR_ACCION,
				"Modificar los datos del socio seleccionado");
		btnActualizar.addActionListener(e -> actualizarSocio());

		JButton btnDesactivar = EstiloUI.crearBoton("Desactivar Socio", EstiloUI.ROJO_ACCION,
				"Marcar al socio seleccionado como INACTIVO");
		btnDesactivar.addActionListener(e -> cambiarEstado(false));

		JButton btnReactivar = EstiloUI.crearBoton("Reactivar Socio", EstiloUI.AZUL_ACENTO,
				"Marcar al socio seleccionado como ACTIVO");
		btnReactivar.addActionListener(e -> cambiarEstado(true));

		panelAcciones.add(btnLimpiar);
		panelAcciones.add(btnVerFicha);
		panelAcciones.add(btnRegistrar);
		panelAcciones.add(btnActualizar);
		panelAcciones.add(btnDesactivar);
		panelAcciones.add(btnReactivar);
		panelForm.add(panelAcciones, BorderLayout.SOUTH);

		add(panelForm, BorderLayout.NORTH);

		// === LISTADO Y BÚSQUEDA ===
		JPanel panelListado = EstiloUI.crearTarjeta("Directorio de Socios Registrados");
		panelListado.setLayout(new BorderLayout(10, 10));

		JPanel barraBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
		barraBusqueda.setOpaque(false);
		barraBusqueda.add(EstiloUI.crearEtiqueta("Buscar socio (CI, Nombre, RUDE o Ítem):"));
		txtBuscar = EstiloUI.crearCampoTexto(24);
		barraBusqueda.add(txtBuscar);

		JButton btnBuscar = EstiloUI.crearBoton("Buscar", EstiloUI.AZUL_ACENTO,
				"Filtrar socios según el texto ingresado");
		btnBuscar.addActionListener(e -> buscarSocios());

		JButton btnMostrarTodos = EstiloUI.crearBoton("Mostrar Todos", EstiloUI.AZUL_MEDIO,
				"Listar todos los estudiantes y docentes registrados");
		btnMostrarTodos.addActionListener(e -> {
			txtBuscar.setText("");
			refrescarDatos();
		});

		barraBusqueda.add(btnBuscar);
		barraBusqueda.add(btnMostrarTodos);
		panelListado.add(barraBusqueda, BorderLayout.NORTH);

		String[] cols = { "ID", "Tipo", "CI", "Nombre Completo", "Teléfono", "Detalle (RUDE/Curso o Ítem/Esp.)", "Límite", "Estado" };
		modeloTabla = new DefaultTableModel(cols, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		tablaSocios = new JTable(modeloTabla);
		tablaSocios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		EstiloUI.estilizarTabla(tablaSocios);
		tablaSocios.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				cargarSocioSeleccionado();
			}
		});

		panelListado.add(new JScrollPane(tablaSocios), BorderLayout.CENTER);
		add(panelListado, BorderLayout.CENTER);
	}

	private void cambiarPanelEspecifico() {
		String tipo = String.valueOf(cboTipoSocio.getSelectedItem());
		cardEspecificos.show(panelEspecificos, tipo);
	}

	public void refrescarDatos() {
		try {
			sociosActuales = sistema.cargarSociosDesdeBD();
			llenarTabla(sociosActuales);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error al cargar socios: " + ex.getMessage(),
					"Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void llenarTabla(List<Socio> lista) {
		modeloTabla.setRowCount(0);
		for (Socio s : lista) {
			String tipo = (s instanceof Docente) ? "DOCENTE" : "ESTUDIANTE";
			String detalle;
			if (s instanceof Estudiante) {
				Estudiante e = (Estudiante) s;
				detalle = "RUDE: " + e.getRude() + " | " + e.getCurso() + " \"" + e.getParalelo() + "\"";
			} else {
				Docente d = (Docente) s;
				detalle = "Ítem: " + d.getItem() + " | " + d.getEspecialidad();
			}
			modeloTabla.addRow(new Object[] {
					s.getIdSocio(),
					tipo,
					s.getCi(),
					s.getNombreCompleto(),
					s.getTelefono(),
					detalle,
					s.obtenerLimitePrestamos(),
					s.isEstadoActivo() ? "ACTIVO" : "INACTIVO"
			});
		}
	}

	private void cargarSocioSeleccionado() {
		int fila = tablaSocios.getSelectedRow();
		if (fila >= 0 && sociosActuales != null && fila < sociosActuales.size()) {
			Socio s = sociosActuales.get(fila);
			idSocioSeleccionado = s.getIdSocio();
			estadoSocioSeleccionado = s.isEstadoActivo();
			txtCi.setText(s.getCi());
			txtNombre.setText(s.getNombreCompleto());
			txtTelefono.setText(s.getTelefono());

			if (s instanceof Estudiante) {
				Estudiante est = (Estudiante) s;
				cboTipoSocio.setSelectedItem("ESTUDIANTE");
				txtRude.setText(est.getRude());
				txtCurso.setText(est.getCurso());
				txtParalelo.setText(est.getParalelo());
				txtItem.setText("");
				txtEspecialidad.setText("");
			} else if (s instanceof Docente) {
				Docente doc = (Docente) s;
				cboTipoSocio.setSelectedItem("DOCENTE");
				txtItem.setText(doc.getItem());
				txtEspecialidad.setText(doc.getEspecialidad());
				txtRude.setText("");
				txtCurso.setText("");
				txtParalelo.setText("");
			}
		}
	}

	private void limpiarFormulario() {
		idSocioSeleccionado = 0;
		estadoSocioSeleccionado = true;
		txtCi.setText("");
		txtNombre.setText("");
		txtTelefono.setText("");
		txtRude.setText("");
		txtCurso.setText("");
		txtParalelo.setText("");
		txtItem.setText("");
		txtEspecialidad.setText("");
		tablaSocios.clearSelection();
		txtCi.requestFocus();
	}

	private Socio construirSocio(int id, boolean activo) {
		String tipo = String.valueOf(cboTipoSocio.getSelectedItem());
		if ("DOCENTE".equals(tipo)) {
			return new Docente(id, txtCi.getText().trim(), txtNombre.getText().trim(),
					txtTelefono.getText().trim(), activo, txtItem.getText().trim(), txtEspecialidad.getText().trim());
		}
		return new Estudiante(id, txtCi.getText().trim(), txtNombre.getText().trim(),
				txtTelefono.getText().trim(), activo, txtRude.getText().trim(), txtCurso.getText().trim(),
				txtParalelo.getText().trim());
	}

	private void registrarSocio() {
		try {
			if (idSocioSeleccionado > 0) {
				JOptionPane.showMessageDialog(this,
						"Tiene un socio seleccionado. Use 'Guardar Cambios' para actualizarlo o 'Limpiar Campos' para registrar uno nuevo.",
						"Acción Separada", JOptionPane.INFORMATION_MESSAGE);
				return;
			}
			Socio nuevo = construirSocio(0, true);
			sistema.registrarSocio(nuevo);
			JOptionPane.showMessageDialog(this, "Socio registrado correctamente.",
					"Registro Exitoso", JOptionPane.INFORMATION_MESSAGE);
			limpiarFormulario();
			refrescarDatos();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación / Error", JOptionPane.WARNING_MESSAGE);
		}
	}

	private void actualizarSocio() {
		try {
			if (idSocioSeleccionado <= 0) {
				JOptionPane.showMessageDialog(this, "Seleccione un socio de la tabla para guardar cambios.",
						"Selección Requerida", JOptionPane.WARNING_MESSAGE);
				return;
			}
			Socio editado = construirSocio(idSocioSeleccionado, estadoSocioSeleccionado);
			sistema.actualizarSocio(editado);
			JOptionPane.showMessageDialog(this, "Datos del socio actualizados correctamente.",
					"Actualización Exitosa", JOptionPane.INFORMATION_MESSAGE);
			limpiarFormulario();
			refrescarDatos();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación / Error", JOptionPane.WARNING_MESSAGE);
		}
	}

	private void cambiarEstado(boolean nuevoEstado) {
		if (idSocioSeleccionado <= 0) {
			JOptionPane.showMessageDialog(this, "Seleccione un socio de la tabla.",
					"Selección Requerida", JOptionPane.WARNING_MESSAGE);
			return;
		}
		try {
			sistema.cambiarEstadoSocio(idSocioSeleccionado, nuevoEstado);
			JOptionPane.showMessageDialog(this,
					"Estado del socio actualizado a " + (nuevoEstado ? "ACTIVO" : "INACTIVO") + ".",
					"Estado Actualizado", JOptionPane.INFORMATION_MESSAGE);
			limpiarFormulario();
			refrescarDatos();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void verFichaSocio() {
		int fila = tablaSocios.getSelectedRow();
		if (fila < 0 || sociosActuales == null || fila >= sociosActuales.size()) {
			JOptionPane.showMessageDialog(this, "Seleccione un socio para visualizar su ficha.",
					"Selección Requerida", JOptionPane.WARNING_MESSAGE);
			return;
		}
		Socio s = sociosActuales.get(fila);
		JOptionPane.showMessageDialog(this, s.obtenerDatosSocio(), "Ficha del Socio", JOptionPane.INFORMATION_MESSAGE);
	}

	private void buscarSocios() {
		try {
			sociosActuales = sistema.buscarSocios(txtBuscar.getText().trim());
			llenarTabla(sociosActuales);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error en la búsqueda: " + ex.getMessage(),
					"Error", JOptionPane.ERROR_MESSAGE);
		}
	}
}
