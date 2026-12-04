package Presentacion;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class EstiloUI {
	public static final Color AZUL_OSCURO = new Color(27, 54, 93);
	public static final Color AZUL_MEDIO = new Color(44, 82, 130);
	public static final Color AZUL_ACENTO = new Color(49, 130, 206);
	public static final Color FONDO_APP = new Color(244, 246, 249);
	public static final Color BLANCO = Color.WHITE;
	public static final Color BORDE_SUAVE = new Color(214, 222, 232);
	public static final Color TEXTO_PRINCIPAL = new Color(30, 41, 59);
	public static final Color TEXTO_SECUNDARIO = new Color(100, 116, 139);
	public static final Color FILA_CEBRA = new Color(248, 250, 252);

	public static final Color VERDE_ACCION = new Color(31, 122, 92);
	public static final Color AMBAR_ACCION = new Color(183, 121, 31);
	public static final Color ROJO_ACCION = new Color(185, 28, 28);
	public static final Color GRIS_ACCION = new Color(100, 116, 139);

	public static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 20);
	public static final Font FUENTE_SUBTITULO = new Font("Segoe UI", Font.BOLD, 14);
	public static final Font FUENTE_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
	public static final Font FUENTE_NEGRITA = new Font("Segoe UI", Font.BOLD, 13);
	public static final Font FUENTE_BOTON = new Font("Segoe UI", Font.BOLD, 12);
	public static final Font FUENTE_MONO = new Font("Consolas", Font.PLAIN, 12);

	public static JButton crearBoton(String texto, Color fondo, String tooltip) {
		JButton btn = new JButton(texto);
		btn.setFont(FUENTE_BOTON);
		btn.setBackground(fondo);
		btn.setForeground(Color.WHITE);
		btn.setFocusPainted(false);
		btn.setOpaque(true);
		btn.setBorderPainted(false);
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btn.setMargin(new Insets(7, 14, 7, 14));
		btn.setToolTipText(tooltip);
		return btn;
	}

	public static JButton crearBotonMenu(String texto) {
		JButton btn = new JButton(texto);
		btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
		btn.setForeground(Color.WHITE);
		btn.setBackground(AZUL_OSCURO);
		btn.setHorizontalAlignment(SwingConstants.LEFT);
		btn.setFocusPainted(false);
		btn.setOpaque(true);
		btn.setBorderPainted(false);
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btn.setBorder(new EmptyBorder(12, 18, 12, 14));
		btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
		return btn;
	}

	public static JPanel crearTarjeta(String tituloSeccion) {
		JPanel panel = new JPanel();
		panel.setBackground(BLANCO);
		Border bordeExterno = new LineBorder(BORDE_SUAVE, 1, true);
		if (tituloSeccion != null && !tituloSeccion.isEmpty()) {
			Border titulo = BorderFactory.createTitledBorder(
					bordeExterno,
					" " + tituloSeccion + " ",
					javax.swing.border.TitledBorder.LEFT,
					javax.swing.border.TitledBorder.TOP,
					FUENTE_SUBTITULO,
					AZUL_OSCURO);
			panel.setBorder(new CompoundBorder(titulo, new EmptyBorder(8, 12, 10, 12)));
		} else {
			panel.setBorder(new CompoundBorder(bordeExterno, new EmptyBorder(12, 14, 12, 14)));
		}
		return panel;
	}

	public static JTextField crearCampoTexto(int columnas) {
		JTextField txt = new JTextField(columnas);
		txt.setFont(FUENTE_NORMAL);
		txt.setForeground(TEXTO_PRINCIPAL);
		txt.setBorder(new CompoundBorder(
				new LineBorder(BORDE_SUAVE, 1, true),
				new EmptyBorder(5, 8, 5, 8)));
		return txt;
	}

	public static JLabel crearEtiqueta(String texto) {
		JLabel lbl = new JLabel(texto);
		lbl.setFont(FUENTE_NEGRITA);
		lbl.setForeground(TEXTO_PRINCIPAL);
		return lbl;
	}

	public static void estilizarTabla(JTable tabla) {
		tabla.setFont(FUENTE_NORMAL);
		tabla.setRowHeight(28);
		tabla.setGridColor(BORDE_SUAVE);
		tabla.setSelectionBackground(new Color(219, 234, 254));
		tabla.setSelectionForeground(TEXTO_PRINCIPAL);
		tabla.setShowHorizontalLines(true);
		tabla.setShowVerticalLines(false);
		tabla.setFillsViewportHeight(true);

		JTableHeader header = tabla.getTableHeader();
		header.setFont(FUENTE_NEGRITA);
		header.setBackground(AZUL_OSCURO);
		header.setForeground(Color.WHITE);
		header.setReorderingAllowed(false);
		header.setPreferredSize(new Dimension(header.getWidth(), 32));

		DefaultTableCellRenderer cebra = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				if (!isSelected) {
					c.setBackground(row % 2 == 0 ? BLANCO : FILA_CEBRA);
					c.setForeground(TEXTO_PRINCIPAL);
				}
				setBorder(new EmptyBorder(0, 8, 0, 8));
				return c;
			}
		};
		tabla.setDefaultRenderer(Object.class, cebra);
	}
}
