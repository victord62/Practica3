package uchoteles.common.interfaces;

import java.util.List;

import jakarta.ejb.Local;
import uchoteles.common.domain.*;

@Local
public interface IGestionHoteles {
	
	public List<Habitacion> consultarTiposHabitaciones(Hotel h);
	
	public Habitacion agregarTipoHabitacion(Hotel h, Habitacion r);
	
	public Habitacion modificarTipoHabitacion(Hotel h, Habitacion r);
	
	public Habitacion eliminarTipoHabitacion(Hotel h, Habitacion r);
}
