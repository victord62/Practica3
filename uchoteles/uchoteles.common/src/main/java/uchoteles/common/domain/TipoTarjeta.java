package uchoteles.common.domain;

public enum TipoTarjeta {
	CREDITO("Crédito"), DEBITO("Débito");
	
	private final String nombre;
	
	private TipoTarjeta(String nombre) {
		this.nombre = nombre;
	}
	
	public String getNombre() {
		return nombre;
	}
}
