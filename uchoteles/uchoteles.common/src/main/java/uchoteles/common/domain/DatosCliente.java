package uchoteles.common.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
@Entity(name = "DATOSCLIENTES")
public class DatosCliente {
	
	@Id
	@Column(name = "DNI_PK", length = 9)
	private String dni;
	
	@Column(nullable = false, length = 128)
	private String nombre;
	
	@Column(nullable = false, length = 128)
	private String primerApellido;
	
	@Column(nullable = false, length = 128)
	private String segundoApellido;
	
	@Column(nullable = false, length = 255)
	private String email;
}
