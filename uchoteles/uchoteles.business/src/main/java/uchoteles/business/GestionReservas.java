package uchoteles.business;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import uchoteles.common.domain.*;
import uchoteles.common.exceptions.*;
import uchoteles.common.interfaces.*;

public class GestionReservas implements IGestionReservasUsuario, IGestionReservasGerente {
	
	private IReservasDAO reservasDAO;
	private IHotelesDAO hotelesDAO;
	
	@Override
	public Reserva crearReserva(LocalDate fechaEntrada, LocalDate fechaSalida, 
			List<ReservaHabitacion> habitaciones, Hotel hotel) {
		if ((fechaEntrada == null) || (fechaSalida == null)) {
			throw new IllegalArgumentException();
		}
		
		if (fechaEntrada.isAfter(fechaSalida) || fechaEntrada.isEqual(fechaSalida)) {
			throw new InvalidDataException();
		}
		
		if ((habitaciones == null) || (habitaciones.size() == 0)) {
			throw new IllegalArgumentException();
		}
		
		if (hotel == null) {
			throw new IllegalArgumentException();
		}
		
		Hotel hotelActual = hotelesDAO.hotel(hotel.getIdHotel());
		
		// el hotel indicado no aparece en la capa de datos
		if (hotelActual == null) {
			throw new InvalidDataException();
		}
		
		Reserva reserva = new Reserva();
		reserva.setFechaEntrada(fechaEntrada);
		reserva.setFechaSalida(fechaSalida);
		reserva.setReservasHabitacion(habitaciones);
		Reserva resultado = reservasDAO.crearReserva(reserva);
		
		List<Reserva> reservasHotel = hotelActual.getReservas();
		reservasHotel.add(reserva);
		hotelActual.setReservas(reservasHotel);
		hotelesDAO.modificarHotel(hotelActual);
		return resultado;
	}
	
	/**
	 * Metodo para confirmar una reserva previemente creada la cual tenia 
	 * algunos detalles pendientes por incluir: los datos de pago, los 
	 * datos del cliente que realiza la reserva, o ambos.
	 * 
	 * @param r la reserva que se desea confirmar con sus datos completos
	 * @param h el hotel para el cual se realiza una reserva de habitaciones
	 * @return la reserva resultante
	 */
	@Override
	public Reserva confirmarReserva(Reserva r, Hotel h) {
		if ((r == null) || (h == null)) {
			throw new IllegalArgumentException();
		}
		
		if ((r.getDatosCliente() == null) || (r.getDatosPago() == null)) {
			throw new IllegalArgumentException();
		}
		
		Hotel hotelActual = hotelesDAO.hotel(h.getIdHotel());
		
		// el hotel indicado no aparece en la capa de datos
		if (hotelActual == null) {
			throw new InvalidDataException();
		}
		
		List<Reserva> reservas = hotelActual.getReservas();
		boolean encontrado = false;
		int posicion = 0;
		
		while ((posicion < reservas.size()) && encontrado == false) {
			Reserva reservaActual = reservas.get(posicion);
			
			if (reservaActual.getIdReserva() == r.getIdReserva()) {
				encontrado = true;
				
				boolean fechaRealizacion = (reservaActual.getFechaRealizacion() == r.getFechaRealizacion());
				boolean fechaEntrada = (reservaActual.getFechaEntrada() == r.getFechaEntrada());
				boolean fechaSalida = (reservaActual.getFechaSalida() == r.getFechaSalida());
				boolean habitaciones = (reservaActual.getReservasHabitacion().equals(r.getReservasHabitacion()));
				
				// se han modificado parametros de la reserva previamente establecidos
				if (!fechaRealizacion || !fechaEntrada || !fechaSalida || !habitaciones) {
					throw new InvalidDataException();
				}
					
				// la reserva ya fue confirmada previamente
				if (reservaActual.isCompletada()) {
					return null;
				}
			}
		}
		
		// el hotel indicado no contiene la reserva indicada
		if (encontrado == false) {
			throw new InvalidDataException();
		}
		
		if (reservasDAO.reserva(r.getIdReserva()) != null) {
			return reservasDAO.modificarReserva(r);
		} else {
			return null;
		}
	}
	
	@Override
	public Reserva cancelarReserva(int idReserva, String dni) {
		if (idReserva < 0) {
			throw new IllegalArgumentException();
		}
		
		if ((dni == null) || (dni.trim().length() == 0)) {
			throw new IllegalArgumentException();
		}
		
		Reserva reserva = reservasDAO.reserva(idReserva);
		
		// la reserva indicada no aparece en la capa de datos
		if (reserva == null) {
			throw new InvalidDataException();
		}
		
		if ((reserva.getDatosCliente().getDni().equals(dni))) {
			return reservasDAO.eliminarReserva(reserva);
		} else {
			return null;
		}
	}
	
	@Override
	public Reserva consultarReserva(int idReserva, String dni) {
		if (idReserva < 0) {
			throw new IllegalArgumentException();
		}
		
		if ((dni == null) || (dni.trim().length() == 0)) {
			throw new IllegalArgumentException();
		}
		
		Reserva reserva = reservasDAO.reserva(idReserva);
		
		// la reserva indicada no aparece en la capa de datos
		if (reserva == null) {
			throw new InvalidDataException();
		}
		
		if ((reserva.getDatosCliente().getDni().equals(dni))) {
			return reserva;
		} else {
			return null;
		}
	}
	
	@Override
	public List<Reserva> consultarReservas(Hotel h) {
		if (h == null) {
			throw new IllegalArgumentException();
		}
		
		return reservasDAO.reservasPorHotel(h.getIdHotel());
	}

	@Override
	public List<Habitacion> consultarDisponibilidadHabitaciones(LocalDate fechaEntrada, 
			LocalDate fechaSalida, Hotel h) {
		if ((fechaEntrada == null) || (fechaSalida == null)) {
			throw new IllegalArgumentException();
		}
		
		if (fechaEntrada.isAfter(fechaSalida) || fechaEntrada.isEqual(fechaSalida)) {
			throw new InvalidDataException();
		}
		
		if (h == null) {
			throw new IllegalArgumentException();
		}
		
		Hotel hotelActual = hotelesDAO.hotel(h.getIdHotel());
		
		// el hotel indicado no aparece en la capa de datos
		if (hotelActual == null) {
			throw new InvalidDataException();
		}
		
		List<Reserva> reservas = hotelActual.getReservas();
		List<Habitacion> habitaciones = hotelActual.getHabitaciones();
		Map<TipoHabitacion, Integer> habitacionesRef = new HashMap<>();
		
		// optimizacion algoritmica
		for (int i = 0; i < habitaciones.size(); i++) {
			habitacionesRef.put(habitaciones.get(i).getTipo(), i);
		}
		
		for (Reserva reserva : reservas) {
			boolean solapeInicio = reserva.getFechaSalida().isAfter(fechaEntrada);
			boolean solapeFinal = reserva.getFechaEntrada().isBefore(fechaSalida);
			
			if (solapeInicio || solapeFinal) {
				List<ReservaHabitacion> reservaHabitaciones = reserva.getReservasHabitacion();
				
				for (ReservaHabitacion reservaHabitacion: reservaHabitaciones) {
					TipoHabitacion reservaHabitacionTipo = reservaHabitacion.getHabitacion().getTipo();
					int habitacionRef = habitacionesRef.get(reservaHabitacionTipo);
					int existentes = habitaciones.get(habitacionRef).getExistentes();
					existentes = existentes - reservaHabitacion.getNumHabitaciones();
					habitaciones.get(habitacionRef).setExistentes(existentes);
				}
			}
		}
		
		return habitaciones;
	}
}
