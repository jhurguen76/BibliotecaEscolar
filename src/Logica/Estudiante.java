package Logica;

public class Estudiante extends Socio {
	private static final long serialVersionUID = 1L;

	private String rude;
	private String curso;
	private String paralelo;

	public Estudiante() {
		super();
	}

	public Estudiante(int idSocio, String ci, String nombreCompleto, String telefono, boolean estadoActivo,
			String rude, String curso, String paralelo) {
		super(idSocio, ci, nombreCompleto, telefono, estadoActivo);
		this.rude = rude;
		this.curso = curso;
		this.paralelo = paralelo;
	}

	public String getRude() {
		return rude;
	}

	public void setRude(String rude) {
		this.rude = rude;
	}

	public String getCurso() {
		return curso;
	}

	public void setCurso(String curso) {
		this.curso = curso;
	}

	public String getParalelo() {
		return paralelo;
	}

	public void setParalelo(String paralelo) {
		this.paralelo = paralelo;
	}

	@Override
	public int obtenerLimitePrestamos() {
		return 3;
	}

	@Override
	public String obtenerDatosSocio() {
		return "[ESTUDIANTE] " + super.obtenerDatosSocio()
				+ " | RUDE: " + rude
				+ " | Curso: " + curso + " \"" + paralelo + "\"";
	}

	@Override
	public String toString() {
		return "[Est] " + ci + " - " + nombreCompleto + " (" + curso + " " + paralelo + ")";
	}
}
