package uchoteles.common.interfaces;

import java.util.List;

import jakarta.ejb.Local;
import uchoteles.common.domain.*;

@Local
public interface IReservasDAO {
	
	public List<Reserva> reservas();
	
	public Reserva reserva(int idReserva);
	
	public Reserva crearReserva(Reserva r);
	
	public Reserva modificarReserva(Reserva r);
	
	public Reserva eliminarReserva(Reserva r);
	
	public List<Reserva> reservasPorHotel(int idHotel);
}
