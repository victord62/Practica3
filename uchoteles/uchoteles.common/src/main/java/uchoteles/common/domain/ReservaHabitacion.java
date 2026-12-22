package uchoteles.common.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.TableGenerator;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
@Entity(name = "RESERVASHABITACIONES")
public class ReservaHabitacion {
	
	@Id
	@Column(name = "IDRESERVAHABITACION_PK")
	@GeneratedValue(strategy = GenerationType.TABLE, generator = "RESERVASHABITACIONES")
	@TableGenerator(name = "RESERVASHABITACIONES", allocationSize = 1)
	private int idReservaHabitacion;
	
	@Column(nullable = false)
	private int numHabitaciones;
	
	@Column(nullable = false)
	private double precioPorHabitacion;
	
	@ManyToOne(optional = false)
	@JoinColumn(name = "HABITACION_FK", nullable = false)
	private Habitacion habitacion;
}
