package uchoteles.business;

import java.util.List;

import jakarta.annotation.security.DeclareRoles;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import lombok.NoArgsConstructor;
import uchoteles.common.domain.*;
import uchoteles.common.exceptions.InvalidDataException;
import uchoteles.common.interfaces.*;

@Stateless
@NoArgsConstructor
@DeclareRoles("GERENTE")
public class GestionHoteles implements IConsultaHoteles, IGestionHoteles {
	
	@EJB
	private IHotelesDAO hotelesDAO;
	
	@Override
	@RolesAllowed("GERENTE")
	public List<Habitacion> consultarTiposHabitaciones(Hotel h) {
		if (h == null) {
			throw new IllegalArgumentException();
		}
		
		Hotel hotelActual = hotelesDAO.hotel(h.getIdHotel());
		return hotelActual.getHabitaciones();
	}

	@Override
	@RolesAllowed("GERENTE")
	public Habitacion agregarTipoHabitacion(Hotel h, Habitacion r) {
		if ((h == null) || (r == null)) {
			throw new IllegalArgumentException();
		}
		
		Hotel hotelActual = hotelesDAO.hotel(h.getIdHotel());
		
		// el hotel indicado no aparece en la capa de datos
		if (hotelActual == null) {
			throw new InvalidDataException();
		}
		
		List<Habitacion> habitaciones = hotelActual.getHabitaciones();
		
		// el hotel ya tiene habitaciones del tipo de la habitacion indicada
		for (Habitacion habitacion : habitaciones) {
			if (habitacion.getTipo().equals(r.getTipo())) {
				return null;
			}
		}
		
		habitaciones.add(r);
		hotelActual.setHabitaciones(habitaciones);
		hotelesDAO.modificarHotel(hotelActual);
		return r;
	}

	@Override
	@RolesAllowed("GERENTE")
	public Habitacion modificarTipoHabitacion(Hotel h, Habitacion r) {
		if ((h == null) || (r == null)) {
			throw new IllegalArgumentException();
		}
		
		Hotel hotelActual = hotelesDAO.hotel(h.getIdHotel());
		
		// el hotel indicado no aparece en la capa de datos
		if (hotelActual == null) {
			throw new InvalidDataException();
		}
		
		List<Habitacion> habitaciones = hotelActual.getHabitaciones();
		boolean encontrado = false;
		int posicion = 0;
		
		while ((posicion < habitaciones.size()) && encontrado == false) {
			if (habitaciones.get(posicion).getIdHabitacion() == r.getIdHabitacion()) {
				habitaciones.remove(posicion);
				habitaciones.add(r);
				encontrado = true;
			}
			posicion++;
		}
		
		hotelActual.setHabitaciones(habitaciones);
		hotelesDAO.modificarHotel(hotelActual);
		return r;
	}

	@Override
	@RolesAllowed("GERENTE")
	public Habitacion eliminarTipoHabitacion(Hotel h, Habitacion r) {
		if ((h == null) || (r == null)) {
			throw new IllegalArgumentException();
		}
		
		Hotel hotelActual = hotelesDAO.hotel(h.getIdHotel());

		// el hotel indicado no aparece en la capa de datos
		if (hotelActual == null) {
			throw new InvalidDataException();
		}
		
		List<Habitacion> habitaciones = hotelActual.getHabitaciones();
		
		// la habitacion indicada no aparece en el hotel, no se borra nada
		if (habitaciones.remove(r) == false) {
			return null;
		}
		
		hotelActual.setHabitaciones(habitaciones);
		hotelesDAO.modificarHotel(hotelActual);
		return r;
	}

	@Override
	public Hotel buscarHotelNombre(String nombre) {
		if ((nombre == null) || (nombre.trim().length() == 0)) {
			throw new IllegalArgumentException();
		}
		
		return hotelesDAO.hotelPorNombre(nombre);
	}

	@Override
	public List<Hotel> buscarHotelLocalidad(String localidad) {
		if ((localidad == null) || (localidad.trim().length() == 0)) {
			throw new IllegalArgumentException();
		}
		
		return hotelesDAO.hotelesPorLocalidad(localidad);
	}
}
