package Logica;

import java.io.Serializable;

public abstract class Socio implements Serializable {
	private static final long serialVersionUID = 1L;

	protected int idSocio;
	protected String ci;
	protected String nombreCompleto;
	protected String telefono;
	protected boolean estadoActivo;

	public Socio() {
		this.estadoActivo = true;
	}

	public Socio(int idSocio, String ci, String nombreCompleto, String telefono, boolean estadoActivo) {
		this.idSocio = idSocio;
		this.ci = ci;
		this.nombreCompleto = nombreCompleto;
		this.telefono = telefono;
		this.estadoActivo = estadoActivo;
	}

	public int getIdSocio() {
		return idSocio;
	}

	public void setIdSocio(int idSocio) {
		this.idSocio = idSocio;
	}

	public String getCi() {
		return ci;
	}

	public void setCi(String ci) {
		this.ci = ci;
	}

	public String getNombreCompleto() {
		return nombreCompleto;
	}

	public void setNombreCompleto(String nombreCompleto) {
		this.nombreCompleto = nombreCompleto;
	}

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	public boolean isEstadoActivo() {
		return estadoActivo;
	}

	public void setEstadoActivo(boolean estadoActivo) {
		this.estadoActivo = estadoActivo;
	}

	public String obtenerDatosSocio() {
		return "ID: " + idSocio
				+ " | CI: " + ci
				+ " | Nombre: " + nombreCompleto
				+ " | Teléfono: " + (telefono != null ? telefono : "")
				+ " | Estado: " + (estadoActivo ? "ACTIVO" : "INACTIVO")
				+ " | Límite préstamos: " + obtenerLimitePrestamos();
	}

	public abstract int obtenerLimitePrestamos();

	@Override
	public String toString() {
		return ci + " - " + nombreCompleto;
	}
}
