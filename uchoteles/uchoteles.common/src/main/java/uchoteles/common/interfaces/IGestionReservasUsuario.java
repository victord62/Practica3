package uchoteles.common.interfaces;

import java.time.LocalDate;
import java.util.List;

import jakarta.ejb.Local;
import uchoteles.common.domain.*;

@Local
public interface IGestionReservasUsuario {
	
	public Reserva crearReserva(LocalDate fechaEntrada, LocalDate fechaSalida, 
			List<ReservaHabitacion> habitaciones, Hotel hotel);
	
	public Reserva confirmarReserva(Reserva r, Hotel h);
	
	public Reserva cancelarReserva(int idReserva, String dni);
	
	public Reserva consultarReserva(int idReserva, String dni);
	
	public List<Habitacion> consultarDisponibilidadHabitaciones(
			LocalDate fechaEntrada, LocalDate fechaSalida, Hotel h);
}
