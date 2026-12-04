package Logica;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Devolucion implements Serializable {
	private static final long serialVersionUID = 1L;

	private int idDevolucion;
	private LocalDate fechaEntregaReal;
	private String observaciones;
	private Multa multa;
	private int diasRetrasoCalculados;

	public Devolucion() {
	}

	public Devolucion(int idDevolucion, LocalDate fechaEntregaReal, String observaciones) {
		this.idDevolucion = idDevolucion;
		this.fechaEntregaReal = fechaEntregaReal;
		this.observaciones = (observaciones != null) ? observaciones : "";
	}

	public int getIdDevolucion() {
		return idDevolucion;
	}

	public void setIdDevolucion(int idDevolucion) {
		this.idDevolucion = idDevolucion;
	}

	public LocalDate getFechaEntregaReal() {
		return fechaEntregaReal;
	}

	public void setFechaEntregaReal(LocalDate fechaEntregaReal) {
		this.fechaEntregaReal = fechaEntregaReal;
	}

	public String getObservaciones() {
		return observaciones;
	}

	public void setObservaciones(String observaciones) {
		this.observaciones = observaciones;
	}

	public Multa getMulta() {
		return multa;
	}

	public void setMulta(Multa multa) {
		this.multa = multa;
	}

	public int getDiasRetrasoCalculados() {
		return diasRetrasoCalculados;
	}

	public int calcularDiasRetraso(LocalDate fechaPrevista) {
		if (fechaPrevista == null || fechaEntregaReal == null) {
			this.diasRetrasoCalculados = 0;
			return 0;
		}
		long diferencia = ChronoUnit.DAYS.between(fechaPrevista, fechaEntregaReal);
		this.diasRetrasoCalculados = (diferencia > 0) ? (int) diferencia : 0;
		return this.diasRetrasoCalculados;
	}

	public Multa generarMulta(ICalculoMulta estrategia) {
		if (estrategia == null) {
			throw new IllegalArgumentException("Debe indicar una estrategia de cálculo de multa.");
		}
		Multa nuevaMulta = new Multa(0, this.diasRetrasoCalculados, estrategia);
		this.multa = nuevaMulta;
		return nuevaMulta;
	}
}
