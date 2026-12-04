package Presentacion;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import Logica.Libro;
import Logica.SistemaBiblioteca;

public class pLibros extends JPanel {
	private static final long serialVersionUID = 1L;

	private final SistemaBiblioteca sistema;
	private int idLibroSeleccionado = 0;

	private JTextField txtIsbn;
	private JTextField txtTitulo;
	private JTextField txtAutor;
	private JTextField txtCategoria;
	private JTextField txtStock;

	private JComboBox<String> cboCriterio;
	private JTextField txtBuscar;
	private JTable tablaLibros;
	private DefaultTableModel modeloTabla;

	public pLibros(SistemaBiblioteca sistema) {
		this.sistema = sistema;
		setLayout(new BorderLayout(14, 14));
		setBackground(EstiloUI.FONDO_APP);
		setBorder(new EmptyBorder(16, 18, 16, 18));

		// === FORMULARIO DE REGISTRO Y EDICIÓN ===
		JPanel panelForm = EstiloUI.crearTarjeta("Datos del Libro");
		panelForm.setLayout(new BorderLayout(10, 10));

		JPanel campos = new JPanel(new GridBagLayout());
		campos.setOpaque(false);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(6, 8, 6, 8);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		txtIsbn = EstiloUI.crearCampoTexto(16);
		txtTitulo = EstiloUI.crearCampoTexto(24);
		txtAutor = EstiloUI.crearCampoTexto(20);
		txtCategoria = EstiloUI.crearCampoTexto(16);
		txtStock = EstiloUI.crearCampoTexto(8);

		gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
		campos.add(EstiloUI.crearEtiqueta("ISBN *:"), gbc);
		gbc.gridx = 1; gbc.weightx = 0.4;
		campos.add(txtIsbn, gbc);

		gbc.gridx = 2; gbc.weightx = 0;
		campos.add(EstiloUI.crearEtiqueta("Título *:"), gbc);
		gbc.gridx = 3; gbc.weightx = 0.6;
		campos.add(txtTitulo, gbc);

		gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
		campos.add(EstiloUI.crearEtiqueta("Autor *:"), gbc);
		gbc.gridx = 1; gbc.weightx = 0.4;
		campos.add(txtAutor, gbc);

		gbc.gridx = 2; gbc.weightx = 0;
		campos.add(EstiloUI.crearEtiqueta("Categoría *:"), gbc);
		gbc.gridx = 3; gbc.weightx = 0.6;
		campos.add(txtCategoria, gbc);

		gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
		campos.add(EstiloUI.crearEtiqueta("Stock Disponible *:"), gbc);
		gbc.gridx = 1; gbc.weightx = 0.4;
		campos.add(txtStock, gbc);

		panelForm.add(campos, BorderLayout.CENTER);

		// Botones estrictamente separados (una función por botón)
		JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
		panelAcciones.setOpaque(false);

		JButton btnLimpiar = EstiloUI.crearBoton("Limpiar Campos", EstiloUI.GRIS_ACCION,
				"Vaciar el formulario y deseleccionar la tabla");
		btnLimpiar.addActionListener(e -> limpiarFormulario());

		JButton btnRegistrar = EstiloUI.crearBoton("Registrar Nuevo", EstiloUI.VERDE_ACCION,
				"Agregar un libro nuevo al catálogo");
		btnRegistrar.addActionListener(e -> registrarLibro());

		JButton btnActualizar = EstiloUI.crearBoton("Guardar Cambios", EstiloUI.AMBAR_ACCION,
				"Actualizar únicamente el libro seleccionado en la tabla");
		btnActualizar.addActionListener(e -> actualizarLibro());

		JButton btnBaja = EstiloUI.crearBoton("Dar de Baja", EstiloUI.ROJO_ACCION,
				"Dar de baja lógica al libro seleccionado");
		btnBaja.addActionListener(e -> darDeBajaLibro());

		panelAcciones.add(btnLimpiar);
		panelAcciones.add(btnRegistrar);
		panelAcciones.add(btnActualizar);
		panelAcciones.add(btnBaja);
		panelForm.add(panelAcciones, BorderLayout.SOUTH);

		add(panelForm, BorderLayout.NORTH);

		// === CATÁLOGO Y BÚSQUEDA ===
		JPanel panelListado = EstiloUI.crearTarjeta("Catálogo de Libros");
		panelListado.setLayout(new BorderLayout(10, 10));

		JPanel barraBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
		barraBusqueda.setOpaque(false);

		barraBusqueda.add(EstiloUI.crearEtiqueta("Buscar por:"));
		cboCriterio = new JComboBox<>(new String[] { "Título", "Autor", "Categoría" });
		cboCriterio.setFont(EstiloUI.FUENTE_NORMAL);
		barraBusqueda.add(cboCriterio);

		txtBuscar = EstiloUI.crearCampoTexto(24);
		barraBusqueda.add(txtBuscar);

		JButton btnBuscar = EstiloUI.crearBoton("Buscar", EstiloUI.AZUL_ACENTO,
				"Filtrar el catálogo según el criterio seleccionado");
		btnBuscar.addActionListener(e -> buscarLibros());

		JButton btnMostrarTodos = EstiloUI.crearBoton("Mostrar Todos", EstiloUI.AZUL_MEDIO,
				"Quitar filtros y listar todo el catálogo activo");
		btnMostrarTodos.addActionListener(e -> {
			txtBuscar.setText("");
			refrescarDatos();
		});

		barraBusqueda.add(btnBuscar);
		barraBusqueda.add(btnMostrarTodos);
		panelListado.add(barraBusqueda, BorderLayout.NORTH);

		String[] columnas = { "ID", "ISBN", "Título", "Autor", "Categoría", "Stock", "Disponibilidad" };
		modeloTabla = new DefaultTableModel(columnas, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		tablaLibros = new JTable(modeloTabla);
		tablaLibros.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		EstiloUI.estilizarTabla(tablaLibros);
		tablaLibros.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				cargarSeleccionEnFormulario();
			}
		});

		panelListado.add(new JScrollPane(tablaLibros), BorderLayout.CENTER);
		add(panelListado, BorderLayout.CENTER);
	}

	public void refrescarDatos() {
		try {
			List<Libro> libros = sistema.cargarCatalogoDesdeBD();
			llenarTabla(libros);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error al cargar el catálogo: " + ex.getMessage(),
					"Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void llenarTabla(List<Libro> libros) {
		modeloTabla.setRowCount(0);
		for (Libro l : libros) {
			modeloTabla.addRow(new Object[] {
					l.getIdLibro(),
					l.getIsbn(),
					l.getTitulo(),
					l.getAutor(),
					l.getCategoria(),
					l.getStockDisponible(),
					l.verificarDisponibilidad() ? "DISPONIBLE" : "AGOTADO"
			});
		}
	}

	private void cargarSeleccionEnFormulario() {
		int fila = tablaLibros.getSelectedRow();
		if (fila >= 0) {
			idLibroSeleccionado = (int) modeloTabla.getValueAt(fila, 0);
			txtIsbn.setText(String.valueOf(modeloTabla.getValueAt(fila, 1)));
			txtTitulo.setText(String.valueOf(modeloTabla.getValueAt(fila, 2)));
			txtAutor.setText(String.valueOf(modeloTabla.getValueAt(fila, 3)));
			txtCategoria.setText(String.valueOf(modeloTabla.getValueAt(fila, 4)));
			txtStock.setText(String.valueOf(modeloTabla.getValueAt(fila, 5)));
		}
	}

	private void limpiarFormulario() {
		idLibroSeleccionado = 0;
		txtIsbn.setText("");
		txtTitulo.setText("");
		txtAutor.setText("");
		txtCategoria.setText("");
		txtStock.setText("");
		tablaLibros.clearSelection();
		txtIsbn.requestFocus();
	}

	private Libro leerLibroDesdeFormulario(int id) {
		String stockTexto = txtStock.getText().trim();
		if (stockTexto.isEmpty()) {
			throw new IllegalArgumentException("El campo Stock Disponible es obligatorio.");
		}
		int stock;
		try {
			stock = Integer.parseInt(stockTexto);
		} catch (NumberFormatException ex) {
			throw new IllegalArgumentException("El stock disponible debe ser un número entero válido.");
		}
		return new Libro(id, txtIsbn.getText().trim(), txtTitulo.getText().trim(),
				txtAutor.getText().trim(), txtCategoria.getText().trim(), stock);
	}

	private void registrarLibro() {
		try {
			if (idLibroSeleccionado > 0) {
				JOptionPane.showMessageDialog(this,
						"Actualmente tiene un libro seleccionado. Si desea modificarlo use 'Guardar Cambios', o presione 'Limpiar Campos' para registrar uno nuevo.",
						"Acción Separada", JOptionPane.INFORMATION_MESSAGE);
				return;
			}
			Libro nuevo = leerLibroDesdeFormulario(0);
			sistema.registrarLibro(nuevo);
			JOptionPane.showMessageDialog(this, "Libro registrado correctamente en el catálogo.",
					"Registro Exitoso", JOptionPane.INFORMATION_MESSAGE);
			limpiarFormulario();
			refrescarDatos();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación / Error", JOptionPane.WARNING_MESSAGE);
		}
	}

	private void actualizarLibro() {
		try {
			if (idLibroSeleccionado <= 0) {
				JOptionPane.showMessageDialog(this, "Seleccione primero un libro de la tabla para modificar.",
						"Selección Requerida", JOptionPane.WARNING_MESSAGE);
				return;
			}
			Libro editado = leerLibroDesdeFormulario(idLibroSeleccionado);
			sistema.actualizarLibro(editado);
			JOptionPane.showMessageDialog(this, "Datos del libro actualizados correctamente.",
					"Actualización Exitosa", JOptionPane.INFORMATION_MESSAGE);
			limpiarFormulario();
			refrescarDatos();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación / Error", JOptionPane.WARNING_MESSAGE);
		}
	}

	private void darDeBajaLibro() {
		if (idLibroSeleccionado <= 0) {
			JOptionPane.showMessageDialog(this, "Seleccione un libro de la tabla para dar de baja.",
					"Selección Requerida", JOptionPane.WARNING_MESSAGE);
			return;
		}
		int resp = JOptionPane.showConfirmDialog(this,
				"¿Está seguro de dar de baja lógica el libro \"" + txtTitulo.getText() + "\"?",
				"Confirmar Baja", JOptionPane.YES_NO_OPTION);
		if (resp == JOptionPane.YES_OPTION) {
			try {
				sistema.darDeBajaLibro(idLibroSeleccionado);
				JOptionPane.showMessageDialog(this, "El libro fue dado de baja lógica.",
						"Operación Exitosa", JOptionPane.INFORMATION_MESSAGE);
				limpiarFormulario();
				refrescarDatos();
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	private void buscarLibros() {
		try {
			String criterio = String.valueOf(cboCriterio.getSelectedItem());
			String texto = txtBuscar.getText().trim();
			List<Libro> resultados;
			if ("Título".equals(criterio)) {
				resultados = sistema.buscarPorTitulo(texto);
			} else if ("Autor".equals(criterio)) {
				resultados = sistema.buscarPorAutor(texto);
			} else {
				resultados = sistema.buscarPorCategoria(texto);
			}
			llenarTabla(resultados);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error al buscar libros: " + ex.getMessage(),
					"Error", JOptionPane.ERROR_MESSAGE);
		}
	}
}
