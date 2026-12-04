package Logica;

import java.io.Serializable;

public class MultaEstandar implements ICalculoMulta, Serializable {
	private static final long serialVersionUID = 1L;
	private double tarifaPorDia;

	public MultaEstandar() {
		this.tarifaPorDia = 2.0;
	}

	public MultaEstandar(double tarifaPorDia) {
		if (tarifaPorDia < 0) {
			throw new IllegalArgumentException("La tarifa por día no puede ser negativa.");
		}
		this.tarifaPorDia = tarifaPorDia;
	}

	public double getTarifaPorDia() {
		return tarifaPorDia;
	}

	public void setTarifaPorDia(double tarifaPorDia) {
		if (tarifaPorDia < 0) {
			throw new IllegalArgumentException("La tarifa por día no puede ser negativa.");
		}
		this.tarifaPorDia = tarifaPorDia;
	}

	@Override
	public double calcularMonto(int diasRetraso) {
		if (diasRetraso <= 0) {
			return 0.0;
		}
		return Math.round(diasRetraso * tarifaPorDia * 100.0) / 100.0;
	}

	@Override
	public String toString() {
		return String.format("Tarifa estándar: Bs. %.2f/día", tarifaPorDia);
	}
}
