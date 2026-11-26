package uchoteles.common.interfaces;

import java.util.List;

import uchoteles.common.domain.*;

public interface IGestionHoteles {
	
	public List<Habitacion> consultarTiposHabitaciones(Hotel h);
	
	public Habitacion agregarTipoHabitacion(Hotel h, Habitacion r);
	
	public Habitacion modificarTipoHabitacion(Hotel h, Habitacion r);
	
	public Habitacion eliminarTipoHabitacion(Hotel h, Habitacion r);
}
