package Logica;

import java.io.Serializable;

public class MultaExonerada implements ICalculoMulta, Serializable {
	private static final long serialVersionUID = 1L;
	private String motivoJustificacion;

	public MultaExonerada() {
		this.motivoJustificacion = "Justificación autorizada por dirección";
	}

	public MultaExonerada(String motivoJustificacion) {
		if (motivoJustificacion == null || motivoJustificacion.trim().isEmpty()) {
			throw new IllegalArgumentException("Debe ingresar un motivo de justificación para exonerar la multa.");
		}
		this.motivoJustificacion = motivoJustificacion.trim();
	}

	public String getMotivoJustificacion() {
		return motivoJustificacion;
	}

	public void setMotivoJustificacion(String motivoJustificacion) {
		if (motivoJustificacion == null || motivoJustificacion.trim().isEmpty()) {
			throw new IllegalArgumentException("El motivo de justificación no puede estar vacío.");
		}
		this.motivoJustificacion = motivoJustificacion.trim();
	}

	@Override
	public double calcularMonto(int diasRetraso) {
		return 0.0;
	}

	@Override
	public String toString() {
		return "Exonerada (" + motivoJustificacion + ")";
	}
}
