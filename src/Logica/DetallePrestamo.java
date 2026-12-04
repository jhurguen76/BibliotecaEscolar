package Logica;

import java.io.Serializable;

public class DetallePrestamo implements Serializable {
	private static final long serialVersionUID = 1L;

	private int idDetalle;
	private int cantidad;
	private Libro libro;

	public DetallePrestamo() {
	}

	public DetallePrestamo(int idDetalle, int cantidad, Libro libro) {
		this.idDetalle = idDetalle;
		this.cantidad = cantidad;
		this.libro = libro;
	}

	public int getIdDetalle() {
		return idDetalle;
	}

	public void setIdDetalle(int idDetalle) {
		this.idDetalle = idDetalle;
	}

	public int getCantidad() {
		return cantidad;
	}

	public void setCantidad(int cantidad) {
		this.cantidad = cantidad;
	}

	public Libro getLibro() {
		return libro;
	}

	public void setLibro(Libro libro) {
		this.libro = libro;
	}

	public boolean validarCantidad() {
		return libro != null && cantidad > 0 && libro.verificarDisponibilidad()
				&& cantidad <= libro.getStockDisponible();
	}

	@Override
	public String toString() {
		String titulo = (libro != null) ? libro.getTitulo() : "Sin libro";
		return titulo + " x" + cantidad;
	}
}
