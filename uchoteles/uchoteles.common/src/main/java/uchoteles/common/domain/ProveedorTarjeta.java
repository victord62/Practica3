package uchoteles.common.domain;

public enum ProveedorTarjeta {
	MASTERCARD("Mastercard"), VISA("Visa"), AMERICAN_EXPRESS("American Express");
	
	private final String nombre;
	
	private ProveedorTarjeta(String nombre) {
		this.nombre = nombre;
	}
	
	public String getNombre() {
		return nombre;
	}
}
