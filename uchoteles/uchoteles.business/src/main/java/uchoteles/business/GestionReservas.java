package uchoteles.business;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.security.DeclareRoles;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import lombok.NoArgsConstructor;
import uchoteles.common.domain.*;
import uchoteles.common.exceptions.*;
import uchoteles.common.interfaces.*;

@Stateless
@NoArgsConstructor
@DeclareRoles("GERENTE")
public class GestionReservas implements IGestionReservasUsuario, IGestionReservasGerente {
	
	@EJB
	private IReservasDAO reservasDAO;
	
	@EJB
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
		
		if (fechaEntrada.isBefore(LocalDate.now())) {
			throw new InvalidDataException();
		}
		
		if ((habitaciones == null) || (habitaciones.size() == 0)) {
			throw new IllegalArgumentException();
		}
		
		if (hotel == null) {
			throw new IllegalArgumentException();
		}
		
		Hotel hotelActual = hotelesDAO.hotel(hotel.getIdHotel());
		if (hotelActual == null) {
			throw new InvalidDataException();
		}
		
		List<Habitacion> disponibilidad = consultarDisponibilidadHabitaciones(fechaEntrada, fechaSalida, hotelActual);
		Map<TipoHabitacion, Habitacion> disponibilidadRef = new HashMap<>();
		
		for (int i = 0; i < disponibilidad.size(); i++) {
			disponibilidadRef.put(disponibilidad.get(i).getTipo(), disponibilidad.get(i));
		}
		
		for (ReservaHabitacion habitacion : habitaciones) {
			int necesarias = habitacion.getNumHabitaciones();
			Habitacion habitacionDisponible = disponibilidadRef.get(habitacion.getHabitacion().getTipo());
			int disponibles = habitacionDisponible.getExistentes();
			
			if (necesarias > disponibles) {
				throw new InvalidOperationException();
			}
		}
		
		Reserva reserva = new Reserva();
		reserva.setFechaRealizacion(LocalDateTime.now());
		reserva.setFechaEntrada(fechaEntrada);
		reserva.setFechaSalida(fechaSalida);
		reserva.setReservasHabitacion(habitaciones);
		reserva.setHotel(hotelActual);
		Reserva resultado = reservasDAO.crearReserva(reserva);
		
		List<Reserva> reservasHotel = hotelActual.getReservas();
		
		if (reservasHotel == null) {
			reservasHotel = new ArrayList<Reserva>();
		}
		
		reservasHotel.add(reserva);
		hotelActual.setReservas(reservasHotel);
		hotelesDAO.modificarHotel(hotelActual);
		return resultado;
	}
	
	/**
	 * Metodo para confirmar una reserva previamente creada la cual tenia 
	 * pendiente por incorporar los datos de pago y los datos del cliente
	 * asociados a dicha reserva.
	 * 
	 * @param r la reserva que se desea confirmar con todos sus datos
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
		
		if (comprobarDatosPago(r.getDatosPago()) == false) {
			throw new InvalidDataException();
		}
		
		if (comprobarDatosCliente(r.getDatosCliente()) == false) {
			throw new InvalidDataException();
		}
		
		Hotel hotelActual = hotelesDAO.hotel(h.getIdHotel());
		if (hotelActual == null) {
			throw new InvalidDataException();
		}
		
		Reserva reservaActual = reservasDAO.reserva(r.getIdReserva());
		boolean existe = false;
		
		if (reservaActual != null) {
			existe = true;
			
			if (reservaActual.isCompletada()) {
				throw new InvalidOperationException();
			}
			
			// se ha excedido el periodo maximo para confirmar la reserva
			LocalDateTime fechaAhora = LocalDateTime.now();
			if (Duration.between(reservaActual.getFechaRealizacion(), fechaAhora).compareTo(Duration.ofSeconds(600)) > 0) {
				throw new InvalidOperationException();
			}
		}
		
		List<Reserva> reservasHotel = hotelActual.getReservas();
		boolean encontrada = false;
		int posicion = 0;
		
		while ((posicion < reservasHotel.size()) && encontrada == false) {
			Reserva reservaHotel = reservasHotel.get(posicion);
			
			if (reservaHotel.getIdReserva() == r.getIdReserva()) {
				encontrada = true;
				
				boolean fechaRealizacion = (reservaHotel.getFechaRealizacion() == r.getFechaRealizacion());
				boolean fechaEntrada = (reservaHotel.getFechaEntrada() == r.getFechaEntrada());
				boolean fechaSalida = (reservaHotel.getFechaSalida() == r.getFechaSalida());
				
				// se han modificado las fechas de la reserva previamente establecidas
				if (!fechaRealizacion || !fechaEntrada || !fechaSalida) {
					throw new InvalidDataException();
				}
				
				List<ReservaHabitacion> habitacionesA = reservaHotel.getReservasHabitacion();
				List<ReservaHabitacion> habitacionesB = r.getReservasHabitacion();
				
				// se ha modificado la lista de las habitaciones reservadas previamente establecida
				if (habitacionesA.size() == habitacionesB.size()) {
					for (int i = 0; i < habitacionesA.size(); i++) {
						ReservaHabitacion habitacionA = habitacionesA.get(i);
						ReservaHabitacion habitacionB = habitacionesB.get(i);
						
						boolean idReservaHabitacion = (habitacionA.getIdReservaHabitacion() 
								== habitacionB.getIdReservaHabitacion());
						boolean numHabitaciones = (habitacionA.getNumHabitaciones() 
								== habitacionB.getNumHabitaciones());
						boolean precioPorHabitacion = (habitacionA.getPrecioPorHabitacion() 
								== habitacionB.getPrecioPorHabitacion());
						boolean idHabitacion = (habitacionA.getHabitacion().getIdHabitacion() 
								== habitacionB.getHabitacion().getIdHabitacion());
						
						if (!idReservaHabitacion || !numHabitaciones || !precioPorHabitacion || !idHabitacion) {
							throw new InvalidDataException();
						}
					}
				} else {
					throw new InvalidDataException();
				}
			}
			posicion++;
		}
		
		// la reserva esta registrada pero no es del hotel indicado
		if (existe == true && encontrada == false) {
			throw new InvalidDataException();
		}
		
		// la reserva ni esta registrada ni se encuentra
		if (existe == false && encontrada == false) {
			return null;
		}
		
		return reservasDAO.modificarReserva(r);
	}
	
	/**
	 * Metodo auxiliar para comprobar la validez de los datos de pago
	 * @param datosPago los datos de pago que se desean comprobar
	 * @return true si son validos, false si no lo son
	 */
	private boolean comprobarDatosPago(DatosPago datosPago) {
		String numTarjeta = datosPago.getNumTarjeta();
		String cvc = datosPago.getCvc();
		int mesCaducidad = datosPago.getMesCaducidad();
		int anhoCaducidad = datosPago.getAnhoCaducidad();
		TipoTarjeta tipo = datosPago.getTipo();
		ProveedorTarjeta proveedor = datosPago.getProveedor();
		
		if (numTarjeta == null || cvc == null || tipo == null || proveedor == null) {
			return false;
		}
		
		boolean numTarjetaVacio = numTarjeta.trim().length() == 0;
		boolean cvcVacio = cvc.trim().length() == 0;
		
		if (numTarjetaVacio || cvcVacio) {
			return false;
		}
		
		boolean numTarjetaFormato = numTarjeta.matches("[0-9]{8,19}");
		boolean cvcFormato = cvc.matches("[0-9]{3,4}");
		boolean mesCaducidadFormato = mesCaducidad >= 1 && mesCaducidad <= 12;
		boolean anhoCaducidadFormato = anhoCaducidad >= 2000 && anhoCaducidad <= 9999;
		
		if (!numTarjetaFormato || !cvcFormato || !mesCaducidadFormato || !anhoCaducidadFormato) {
			return false;
		}
		
		LocalDateTime fechaActual = LocalDateTime.now();
		int mesActual = fechaActual.getMonthValue();
		int anhoActual = fechaActual.getYear();
		
		if (anhoCaducidad <= anhoActual) {
			if (anhoCaducidad == anhoActual) {
				if (mesCaducidad < mesActual) {
					return false;
				}
			} else {
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * Metodo auxiliar para comprobar la validez de los datos del cliente
	 * @param datosCliente los datos del cliente que se desean comprobar
	 * @return true si son validos, false si no lo son
	 */
	private boolean comprobarDatosCliente(DatosCliente datosCliente) {
		String dni = datosCliente.getDni();
		String nombre = datosCliente.getNombre();
		String apellido1 = datosCliente.getPrimerApellido();
		String apellido2 = datosCliente.getSegundoApellido();
		String email = datosCliente.getEmail();
		
		if (dni == null || nombre == null || apellido1 == null || email == null) {
			return false;
		}
		
		boolean dniVacio = dni.trim().length() == 0;
		boolean nombreVacio = nombre.trim().length() == 0;
		boolean apellido1Vacio = apellido1.trim().length() == 0;
		boolean apellido2Vacio;
		boolean emailVacio = email.trim().length() == 0;
		
		if (apellido2 == null) {
			apellido2Vacio = false;
		} else {
			apellido2Vacio = apellido2.trim().length() == 0;
		}
		
		if (dniVacio || nombreVacio || apellido1Vacio || apellido2Vacio || emailVacio) {
			return false;
		}
		
		boolean dniLargo = dni.length() > 9;
		boolean nombreLargo = nombre.length() > 128;
		boolean apellido1Largo = apellido1.length() > 128;
		boolean apellido2Largo;
		boolean emailLargo = email.length() > 255;
		
		if (apellido2 == null) {
			apellido2Largo = false;
		} else {
			apellido2Largo = apellido2.length() > 128;
		}
		
		if (dniLargo || nombreLargo || apellido1Largo || apellido2Largo || emailLargo) {
			return false;
		}
		
		boolean dniFormato = dni.matches("[0-9]{8}[A-Z]{1}");
		boolean nombreFormato = nombre.matches("[A-Za-zÀ-ÖØ-öø-ÿ ]+");
		boolean apellido1Formato = apellido1.matches("[A-Za-zÀ-ÖØ-öø-ÿ ]+");
		boolean apellido2Formato;
		boolean emailFormato = email.matches(".+@.+\\.[A-Za-z]{2,}");
		
		if (apellido2 == null) {
			apellido2Formato = true;
		} else {
			apellido2Formato = apellido2.matches("[A-Za-zÀ-ÖØ-öø-ÿ ]+");
		}
		
		if (!dniFormato || !nombreFormato || !apellido1Formato || !apellido2Formato || !emailFormato) {
			return false;
		}
		
		return true;
	}
	
	@Override
	public Reserva cancelarReserva(int idReserva, String dni) {
		if (idReserva < 0) {
			throw new IllegalArgumentException();
		}
		
		if ((dni == null) || (dni.trim().length() == 0)) {
			throw new IllegalArgumentException();
		}
		
		Reserva reservaActual = reservasDAO.reserva(idReserva);
		if (reservaActual == null) {
			throw new InvalidDataException();
		}
		
		if ((reservaActual.getDatosCliente().getDni().equals(dni))) {
			return reservasDAO.eliminarReserva(reservaActual);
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
		
		Reserva reservaActual = reservasDAO.reserva(idReserva);
		if (reservaActual == null) {
			return null;
		}
		
		if ((reservaActual.getDatosCliente().getDni().equals(dni))) {
			return reservaActual;
		} else {
			return null;
		}
	}
	
	@Override
	@RolesAllowed("GERENTE")
	public List<Reserva> consultarReservas(Hotel h) {
		if (h == null) {
			throw new IllegalArgumentException();
		}
		
		return reservasDAO.reservasPorHotel(h);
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
		if (hotelActual == null) {
			throw new InvalidDataException();
		}
		
		List<Reserva> reservas = hotelActual.getReservas();
		List<Habitacion> habitaciones = hotelActual.getHabitaciones();
		
		if ((reservas == null) || (reservas.size() == 0)) {
			return habitaciones;
		}
		
		Map<TipoHabitacion, Integer> habitacionesRef = new HashMap<>();
		List<Habitacion> habitacionesCopia = new ArrayList<Habitacion>();
		
		// doble optimizacion de algoritmo
		for (int i = 0; i < habitaciones.size(); i++) {
			habitacionesRef.put(habitaciones.get(i).getTipo(), i);
			Habitacion habitacion = habitaciones.get(i);
			Habitacion habitacionCopia = new Habitacion();
			habitacionCopia.setIdHabitacion(habitacion.getIdHabitacion());
			habitacionCopia.setPrecioPorNoche(habitacion.getPrecioPorNoche());
			habitacionCopia.setExistentes(habitacion.getExistentes());
			habitacionCopia.setTipo(habitacion.getTipo());
			habitacionesCopia.add(habitacionCopia);
		}
		
		for (Reserva reserva : reservas) {
			boolean solapeInicio = reserva.getFechaSalida().isAfter(fechaEntrada);
			boolean solapeFinal = reserva.getFechaEntrada().isBefore(fechaSalida);
			
			if (solapeInicio || solapeFinal) {
				List<ReservaHabitacion> reservaHabitaciones = reserva.getReservasHabitacion();
				
				for (ReservaHabitacion reservaHabitacion: reservaHabitaciones) {
					TipoHabitacion reservaHabitacionTipo = reservaHabitacion.getHabitacion().getTipo();
					int habitacionRef = habitacionesRef.get(reservaHabitacionTipo);
					int existentes = habitacionesCopia.get(habitacionRef).getExistentes();
					existentes = existentes - reservaHabitacion.getNumHabitaciones();
					habitacionesCopia.get(habitacionRef).setExistentes(existentes);
				}
			}
		}
		
		return habitacionesCopia;
	}
}
