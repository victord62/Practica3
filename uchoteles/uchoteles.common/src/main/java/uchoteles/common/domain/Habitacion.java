package uchoteles.common.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
@Entity
public class Habitacion {
	
	@Id
	@GeneratedValue
	private int idHabitacion;
	
	@Column(nullable = false)
	private double precioPorNoche;
	
	@Column(nullable = false)
	private int existentes;
	
	@Enumerated
	@Column(nullable = false)
	private TipoHabitacion tipo;
}
