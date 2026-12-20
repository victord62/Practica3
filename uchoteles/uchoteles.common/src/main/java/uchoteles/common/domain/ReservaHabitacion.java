package uchoteles.common.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
@Entity
public class ReservaHabitacion {
	
	@Id
	@GeneratedValue
	private int idReservaHabitacion;
	
	@Column(nullable = false)
	private int numHabitaciones;
	
	@Column(nullable = false)
	private double precioPorHabitacion;
	
	@ManyToOne(optional = false)
	@JoinColumn(name = "HABITACION_FK", nullable = false)		// la habitacion tiene que existir ya para ser valida
	private Habitacion habitacion;
}
