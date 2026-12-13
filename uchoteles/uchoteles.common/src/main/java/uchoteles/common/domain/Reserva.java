package uchoteles.common.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class Reserva {
	private int idReserva;
	private LocalDateTime fechaRealizacion;
	private LocalDate fechaEntrada;
	private LocalDate fechaSalida;
	
	private DatosCliente datosCliente;
	private DatosPago datosPago;
	private List<ReservaHabitacion> reservasHabitacion;
	
	public double getImporte() {
		double importe = 0.0;
		
		for (ReservaHabitacion reserva : reservasHabitacion) {
			importe = importe + reserva.getPrecioPorHabitacion() * reserva.getNumHabitaciones();
		}
		
		return importe;
	}
	
	public boolean isCompletada() {
		boolean completada = false;
		
		if (datosCliente != null && datosPago != null) {
			completada = true;
		}
		
		return completada;
	}
}
