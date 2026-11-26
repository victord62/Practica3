package uchoteles.common.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class ReservaHabitacion {
	private int numHabitaciones;
	
	private Habitacion habitacion;
}
