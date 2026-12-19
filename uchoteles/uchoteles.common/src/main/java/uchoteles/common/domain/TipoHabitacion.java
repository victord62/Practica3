package uchoteles.common.domain;

public enum TipoHabitacion {
	INDIVIDUAL("Individual"), DOBLE("Doble"), JUNIOR_SUITE("Junior Suite"), SUITE("Suite");
	
	private final String nombre;
	
	private TipoHabitacion(String nombre) {
		this.nombre = nombre;
	}
	
	public String getNombre() {
		return nombre;
	}
}
