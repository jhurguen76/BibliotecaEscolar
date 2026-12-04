package Logica;

public class Docente extends Socio {
	private static final long serialVersionUID = 1L;

	private String item;
	private String especialidad;

	public Docente() {
		super();
	}

	public Docente(int idSocio, String ci, String nombreCompleto, String telefono, boolean estadoActivo,
			String item, String especialidad) {
		super(idSocio, ci, nombreCompleto, telefono, estadoActivo);
		this.item = item;
		this.especialidad = especialidad;
	}

	public String getItem() {
		return item;
	}

	public void setItem(String item) {
		this.item = item;
	}

	public String getEspecialidad() {
		return especialidad;
	}

	public void setEspecialidad(String especialidad) {
		this.especialidad = especialidad;
	}

	@Override
	public int obtenerLimitePrestamos() {
		return 5;
	}

	@Override
	public String obtenerDatosSocio() {
		return "[DOCENTE] " + super.obtenerDatosSocio()
				+ " | Ítem: " + item
				+ " | Especialidad: " + especialidad;
	}

	@Override
	public String toString() {
		return "[Doc] " + ci + " - " + nombreCompleto + " (" + especialidad + ")";
	}
}
