package Logica;

import java.io.Serializable;

public class Multa implements IReportable, Serializable {
	private static final long serialVersionUID = 1L;

	private int idMulta;
	private int diasRetraso;
	private double montoTotal;
	private boolean pagada;
	private ICalculoMulta estrategiaCalculo;

	public Multa() {
		this.estrategiaCalculo = new MultaEstandar();
	}

	public Multa(int idMulta, int diasRetraso, double montoTotal, boolean pagada) {
		this.idMulta = idMulta;
		this.diasRetraso = diasRetraso;
		this.montoTotal = montoTotal;
		this.pagada = pagada;
		this.estrategiaCalculo = new MultaEstandar();
	}

	public Multa(int idMulta, int diasRetraso, ICalculoMulta estrategiaCalculo) {
		if (estrategiaCalculo == null) {
			throw new IllegalArgumentException("La estrategia de cálculo de multa no puede ser nula.");
		}
		this.idMulta = idMulta;
		this.diasRetraso = Math.max(0, diasRetraso);
		this.estrategiaCalculo = estrategiaCalculo;
		this.montoTotal = estrategiaCalculo.calcularMonto(this.diasRetraso);
		this.pagada = (this.montoTotal == 0.0);
	}

	public int getIdMulta() {
		return idMulta;
	}

	public void setIdMulta(int idMulta) {
		this.idMulta = idMulta;
	}

	public int getDiasRetraso() {
		return diasRetraso;
	}

	public void setDiasRetraso(int diasRetraso) {
		this.diasRetraso = diasRetraso;
	}

	public double getMontoTotal() {
		return montoTotal;
	}

	public void setMontoTotal(double montoTotal) {
		this.montoTotal = montoTotal;
	}

	public boolean isPagada() {
		return pagada;
	}

	public void setPagada(boolean pagada) {
		this.pagada = pagada;
	}

	public ICalculoMulta getEstrategiaCalculo() {
		return estrategiaCalculo;
	}

	public void setEstrategiaCalculo(ICalculoMulta estrategiaCalculo) {
		this.estrategiaCalculo = estrategiaCalculo;
	}

	public void registrarPago() {
		if (this.pagada) {
			throw new IllegalStateException("La multa #" + idMulta + " ya se encuentra pagada.");
		}
		this.pagada = true;
	}

	@Override
	public String generarFormatoTexto() {
		StringBuilder sb = new StringBuilder();
		sb.append("==================================================\n");
		sb.append("         COMPROBANTE DE MULTA - BIBLIOTECA        \n");
		sb.append("==================================================\n");
		sb.append("ID Multa        : ").append(idMulta).append("\n");
		sb.append("Días de retraso : ").append(diasRetraso).append(" día(s)\n");
		sb.append("Modalidad       : ").append(estrategiaCalculo != null ? estrategiaCalculo.toString() : "Estándar").append("\n");
		sb.append(String.format("Monto Total     : Bs. %.2f%n", montoTotal));
		sb.append("Estado          : ").append(pagada ? "PAGADA / CERRADA" : "PENDIENTE DE PAGO").append("\n");
		sb.append("==================================================\n");
		return sb.toString();
	}
}
