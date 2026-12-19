package uchoteles.common.domain;

public enum Categoria {
	STARS_1("*"), STARS_2("**"), STARS_3("***"), STARS_4("****"), STARS_5("*****");
	
	private final String nombre;
	
	private Categoria(String nombre) {
		this.nombre = nombre;
	}
	
	public String getNombre() {
		return nombre;
	}
}
