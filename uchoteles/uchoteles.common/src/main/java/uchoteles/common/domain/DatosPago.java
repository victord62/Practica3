package uchoteles.common.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
@Entity(name = "DATOSPAGO")
public class DatosPago {
	
	@Id
	@Column(name = "NUMTARJETA_PK", length = 19)
	private String numTarjeta;
	
	@Column(nullable = false, length = 4)
	private String cvc;
	
	@Column(nullable = false)
	private int mesCaducidad;
	
	@Column(nullable = false)
	private int anhoCaducidad;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TipoTarjeta tipo;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ProveedorTarjeta proveedor;
}
