package Logica;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Prestamo implements Serializable {
	private static final long serialVersionUID = 1L;

	private int idPrestamo;
	private LocalDate fechaPrestamo;
	private LocalDate fechaDevolucionPrevista;
	private String estado;
	private Socio socio;
	private List<DetallePrestamo> detalles;
	private Devolucion devolucion;

	public Prestamo() {
		this.detalles = new ArrayList<>();
		this.estado = "ACTIVO";
		this.fechaPrestamo = LocalDate.now();
		this.fechaDevolucionPrevista = LocalDate.now().plusDays(7);
	}

	public Prestamo(int idPrestamo, LocalDate fechaPrestamo, LocalDate fechaDevolucionPrevista, String estado,
			Socio socio) {
		this.idPrestamo = idPrestamo;
		this.fechaPrestamo = fechaPrestamo;
		this.fechaDevolucionPrevista = fechaDevolucionPrevista;
		this.estado = estado;
		this.socio = socio;
		this.detalles = new ArrayList<>();
	}

	public int getIdPrestamo() {
		return idPrestamo;
	}

	public void setIdPrestamo(int idPrestamo) {
		this.idPrestamo = idPrestamo;
	}

	public LocalDate getFechaPrestamo() {
		return fechaPrestamo;
	}

	public void setFechaPrestamo(LocalDate fechaPrestamo) {
		this.fechaPrestamo = fechaPrestamo;
	}

	public LocalDate getFechaDevolucionPrevista() {
		return fechaDevolucionPrevista;
	}

	public void setFechaDevolucionPrevista(LocalDate fechaDevolucionPrevista) {
		this.fechaDevolucionPrevista = fechaDevolucionPrevista;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public Socio getSocio() {
		return socio;
	}

	public void setSocio(Socio socio) {
		this.socio = socio;
	}

	public List<DetallePrestamo> getDetalles() {
		return detalles;
	}

	public void setDetalles(List<DetallePrestamo> detalles) {
		this.detalles = (detalles != null) ? detalles : new ArrayList<>();
	}

	public Devolucion getDevolucion() {
		return devolucion;
	}

	public void setDevolucion(Devolucion devolucion) {
		this.devolucion = devolucion;
	}

	public void agregarDetalle(DetallePrestamo detalle) {
		if (detalle == null || detalle.getLibro() == null) {
			throw new IllegalArgumentException("El detalle del préstamo debe contener un libro válido.");
		}
		if (!detalle.validarCantidad()) {
			throw new IllegalArgumentException(
					"Cantidad inválida o stock insuficiente para el libro: " + detalle.getLibro().getTitulo());
		}
		for (DetallePrestamo existente : detalles) {
			if (existente.getLibro().getIdLibro() == detalle.getLibro().getIdLibro()) {
				int nuevaCantidad = existente.getCantidad() + detalle.getCantidad();
				if (nuevaCantidad > detalle.getLibro().getStockDisponible()) {
					throw new IllegalArgumentException("La cantidad acumulada supera el stock disponible ("
							+ detalle.getLibro().getStockDisponible() + ").");
				}
				existente.setCantidad(nuevaCantidad);
				return;
			}
		}
		this.detalles.add(detalle);
	}

	public Devolucion registrarDevolucion(LocalDate fechaReal) {
		if ("DEVUELTO".equalsIgnoreCase(this.estado)) {
			throw new IllegalStateException("El préstamo #" + idPrestamo + " ya fue devuelto anteriormente.");
		}
		if (fechaReal == null) {
			throw new IllegalArgumentException("Debe especificar la fecha real de entrega.");
		}
		if (this.fechaPrestamo != null && fechaReal.isBefore(this.fechaPrestamo)) {
			throw new IllegalArgumentException("La fecha de devolución no puede ser anterior a la fecha del préstamo.");
		}
		Devolucion dev = new Devolucion(0, fechaReal, "");
		dev.calcularDiasRetraso(this.fechaDevolucionPrevista);
		this.estado = "DEVUELTO";
		this.devolucion = dev;
		return dev;
	}

	public int getTotalEjemplares() {
		int total = 0;
		for (DetallePrestamo d : detalles) {
			total += d.getCantidad();
		}
		return total;
	}

	public boolean estaVencido() {
		return "ACTIVO".equalsIgnoreCase(estado)
				&& fechaDevolucionPrevista != null
				&& LocalDate.now().isAfter(fechaDevolucionPrevista);
	}
}
