package uchoteles.common.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
@Entity
public class DatosCliente {
	
	@Id
	private String dni;
	
	@Column(nullable = false)
	private String nombre;
	
	@Column(nullable = false)
	private String primerApellido;
	
	@Column(nullable = false)
	private String segundoApellido;
	
	@Column(nullable = false)
	private String email;
}
