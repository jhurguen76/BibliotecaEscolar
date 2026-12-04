package Logica;

import java.io.Serializable;

public class Libro implements Serializable {
	private static final long serialVersionUID = 1L;

	private int idLibro;
	private String isbn;
	private String titulo;
	private String autor;
	private String categoria;
	private int stockDisponible;

	public Libro() {
	}

	public Libro(int idLibro, String isbn, String titulo, String autor, String categoria, int stockDisponible) {
		this.idLibro = idLibro;
		this.isbn = isbn;
		this.titulo = titulo;
		this.autor = autor;
		this.categoria = categoria;
		this.stockDisponible = stockDisponible;
	}

	public int getIdLibro() {
		return idLibro;
	}

	public void setIdLibro(int idLibro) {
		this.idLibro = idLibro;
	}

	public String getIsbn() {
		return isbn;
	}

	public void setIsbn(String isbn) {
		this.isbn = isbn;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getAutor() {
		return autor;
	}

	public void setAutor(String autor) {
		this.autor = autor;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public int getStockDisponible() {
		return stockDisponible;
	}

	public void setStockDisponible(int stockDisponible) {
		if (stockDisponible < 0) {
			throw new IllegalArgumentException("El stock disponible no puede ser negativo.");
		}
		this.stockDisponible = stockDisponible;
	}

	public boolean verificarDisponibilidad() {
		return this.stockDisponible > 0;
	}

	public void actualizarStock(int cantidad) {
		int nuevoStock = this.stockDisponible + cantidad;
		if (nuevoStock < 0) {
			throw new IllegalArgumentException(
					"Stock insuficiente para el libro \"" + this.titulo + "\". Disponible: " + this.stockDisponible);
		}
		this.stockDisponible = nuevoStock;
	}

	@Override
	public String toString() {
		return titulo + " - " + autor + " [Stock: " + stockDisponible + "]";
	}
}
