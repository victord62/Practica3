package uchoteles.common.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
@Entity(name = "HABITACIONES")
public class Habitacion {
	
	@Id
	@Column(name = "IDHABITACION_PK")
	@GeneratedValue(strategy = GenerationType.TABLE, generator = "HABITACIONES")
	private int idHabitacion;
	
	@Column(nullable = false)
	private double precioPorNoche;
	
	@Column(nullable = false)
	private int existentes;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TipoHabitacion tipo;
}
