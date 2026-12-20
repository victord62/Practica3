package uchoteles.web;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.Setter;
import uchoteles.common.domain.Categoria;
import uchoteles.common.domain.DatosCliente;
import uchoteles.common.domain.DatosPago;
import uchoteles.common.domain.Habitacion;
import uchoteles.common.domain.Hotel;
import uchoteles.common.domain.ProveedorTarjeta;
import uchoteles.common.domain.Reserva;
import uchoteles.common.domain.ReservaHabitacion;
import uchoteles.common.domain.TipoHabitacion;
import uchoteles.common.domain.TipoTarjeta;
import uchoteles.common.interfaces.IHotelesDAO;
import uchoteles.common.interfaces.IReservasDAO;

@Named
@RequestScoped
@Getter @Setter
public class TestingBean {
	
	@EJB
	private IReservasDAO reservasDAO;
	
	@EJB
	private IHotelesDAO hotelesDAO;
	
	public static DatosCliente cliente1;
	public static DatosPago tarjeta1;
	public static Habitacion habitacion1;
	public static Reserva reserva1;
	
	/*
	 * IMPORTANTE: GestionDatos.DATOS_EJEMPLO = false
	 * IMPORTANTE: Desactivar pruebas unitarias DAO
	 */
	
	public static void initData() {
		cliente1 = new DatosCliente();
		cliente1.setDni("12345678D");
		cliente1.setNombre("Marta");
		cliente1.setPrimerApellido("Arroyo");
		cliente1.setSegundoApellido("Garcia");
		cliente1.setEmail("mar@telefonica.net");
		
		tarjeta1 = new DatosPago();
		tarjeta1.setNumTarjeta("91722");
		tarjeta1.setCvc("930");
		tarjeta1.setMesCaducidad(7);
		tarjeta1.setAnhoCaducidad(2030);
		tarjeta1.setTipo(TipoTarjeta.DEBITO);
		tarjeta1.setProveedor(ProveedorTarjeta.MASTERCARD);
		
		habitacion1 = new Habitacion();
		habitacion1.setIdHabitacion(100);
		habitacion1.setPrecioPorNoche(90.0);
		habitacion1.setExistentes(10);
		habitacion1.setTipo(TipoHabitacion.DOBLE);
		
		ReservaHabitacion reservaHabitacion = new ReservaHabitacion();
		reservaHabitacion.setHabitacion(habitacion1);
		reservaHabitacion.setNumHabitaciones(2);
		reservaHabitacion.setPrecioPorHabitacion(90.0);
		List<ReservaHabitacion> reservasHabitaciones = new ArrayList<ReservaHabitacion>();
		reservasHabitaciones.add(reservaHabitacion);
		
		reserva1 = new Reserva();
		reserva1.setReservasHabitacion(reservasHabitaciones);
	}
	
	/**
	 * Test U1.1:
	 * Nueva reserva completa
	 */
	public String operacion1() {
		int num = 1;
		initData();
		
		List<Habitacion> habitacionesHotel1 = new ArrayList<Habitacion>();
		habitacionesHotel1.add(habitacion1);
		
		Hotel hotel1 = new Hotel();
		hotel1.setIdHotel(1);
		hotel1.setNombre("Gran Hotel Bali");
		hotel1.setDireccion("Calle Luis Prendes 4");
		hotel1.setLocalidad("Benidorm");
		hotel1.setCategoria(Categoria.STARS_5);
		hotel1.setReservas(null);
		hotel1.setHabitaciones(habitacionesHotel1);
		hotelesDAO.crearHotel(hotel1);
		
		// prueba empieza aqui
		
		LocalDateTime fechaRealizacion = LocalDateTime.parse("2026-10-27T11:55");
		LocalDate fechaEntrada = LocalDate.parse("2026-11-19");
		LocalDate fechaSalida = LocalDate.parse("2026-11-20");
		
		Reserva reserva = copyReserva(reserva1);
		reserva.setFechaRealizacion(fechaRealizacion);
		reserva.setFechaEntrada(fechaEntrada);
		reserva.setFechaSalida(fechaSalida);
		reserva.setDatosCliente(cliente1);
		reserva.setDatosPago(tarjeta1);
		
		reservasDAO.crearReserva(reserva);
		String mensaje = "Operación " + num + " ejecutada con éxito.";
		FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
		return "error.xhtml";
	}
	
	/**
	 * Test U1.2:
	 * Nueva reserva incompleta, sin cliente ni tarjeta
	 */
	public String operacion2() {
		int num = 2;
		initData();
		
		List<Habitacion> habitacionesHotel1 = new ArrayList<Habitacion>();
		habitacionesHotel1.add(habitacion1);
		
		Hotel hotel1 = new Hotel();
		hotel1.setIdHotel(1);
		hotel1.setNombre("Gran Hotel Bali");
		hotel1.setDireccion("Calle Luis Prendes 4");
		hotel1.setLocalidad("Benidorm");
		hotel1.setCategoria(Categoria.STARS_5);
		hotel1.setReservas(null);
		hotel1.setHabitaciones(habitacionesHotel1);
		hotelesDAO.crearHotel(hotel1);
		
		// prueba empieza aqui
		
		LocalDateTime fechaRealizacion = LocalDateTime.parse("2026-10-28T11:55");
		LocalDate fechaEntrada = LocalDate.parse("2026-11-22");
		LocalDate fechaSalida = LocalDate.parse("2026-11-23");
		
		Reserva reserva = copyReserva(reserva1);
		reserva.setFechaRealizacion(fechaRealizacion);
		reserva.setFechaEntrada(fechaEntrada);
		reserva.setFechaSalida(fechaSalida);
		reserva.setDatosCliente(null);
		reserva.setDatosPago(null);
		
		reservasDAO.crearReserva(reserva);
		String mensaje = "Operación " + num + " ejecutada con éxito.";
		FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
		return "error.xhtml";
	}
	
	/**
	 * Test U1.3:
	 * La lista de habitaciones de la reserva es nula
	 */
	public String operacion3() {
		int num = 3;
		initData();
		
		List<Habitacion> habitacionesHotel1 = new ArrayList<Habitacion>();
		habitacionesHotel1.add(habitacion1);
		
		Hotel hotel1 = new Hotel();
		hotel1.setIdHotel(1);
		hotel1.setNombre("Gran Hotel Bali");
		hotel1.setDireccion("Calle Luis Prendes 4");
		hotel1.setLocalidad("Benidorm");
		hotel1.setCategoria(Categoria.STARS_5);
		hotel1.setReservas(null);
		hotel1.setHabitaciones(habitacionesHotel1);
		hotelesDAO.crearHotel(hotel1);
		
		// prueba empieza aqui
		
		LocalDateTime fechaRealizacion = LocalDateTime.parse("2026-10-29T11:55");
		LocalDate fechaEntrada = LocalDate.parse("2026-11-25");
		LocalDate fechaSalida = LocalDate.parse("2026-11-26");
		
		Reserva reserva = copyReserva(reserva1);
		reserva.setFechaRealizacion(fechaRealizacion);
		reserva.setFechaEntrada(fechaEntrada);
		reserva.setFechaSalida(fechaSalida);
		reserva.setDatosCliente(cliente1);
		reserva.setDatosPago(tarjeta1);
		reserva.setReservasHabitacion(null);
		
		reservasDAO.crearReserva(reserva);
		String mensaje = "Operación " + num + " ejecutada con éxito.";
		FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
		return "error.xhtml";
	}
	
	/**
	 * Test U1.4:
	 * La lista de habitaciones de la reserva esta vacia
	 */
	public String operacion4() {
		int num = 4;
		initData();
		
		List<Habitacion> habitacionesHotel1 = new ArrayList<Habitacion>();
		habitacionesHotel1.add(habitacion1);
		
		Hotel hotel1 = new Hotel();
		hotel1.setIdHotel(1);
		hotel1.setNombre("Gran Hotel Bali");
		hotel1.setDireccion("Calle Luis Prendes 4");
		hotel1.setLocalidad("Benidorm");
		hotel1.setCategoria(Categoria.STARS_5);
		hotel1.setReservas(null);
		hotel1.setHabitaciones(habitacionesHotel1);
		hotelesDAO.crearHotel(hotel1);
		
		// prueba empieza aqui
		
		LocalDateTime fechaRealizacion = LocalDateTime.parse("2026-10-29T11:55");
		LocalDate fechaEntrada = LocalDate.parse("2026-11-25");
		LocalDate fechaSalida = LocalDate.parse("2026-11-26");
		List<ReservaHabitacion> reservasHabitaciones = new ArrayList<ReservaHabitacion>();
		
		Reserva reserva = copyReserva(reserva1);
		reserva.setFechaRealizacion(fechaRealizacion);
		reserva.setFechaEntrada(fechaEntrada);
		reserva.setFechaSalida(fechaSalida);
		reserva.setDatosCliente(cliente1);
		reserva.setDatosPago(tarjeta1);
		reserva.setReservasHabitacion(reservasHabitaciones);
		
		reservasDAO.crearReserva(reserva);
		String mensaje = "Operación " + num + " ejecutada con éxito.";
		FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
		return "error.xhtml";
	}
	
	/**
	 * Test U1:
	 * No existe alguna de las habitaciones indicadas
	 */
	/*
	 * SOLO FUNCIONA CON FLUSH
	 * IllegalStateException ?
	 */
	public String operacion5() {
		int num = 5;
		initData();
		
		List<Habitacion> habitacionesHotel1 = new ArrayList<Habitacion>();
		habitacionesHotel1.add(habitacion1);
		
		Hotel hotel1 = new Hotel();
		hotel1.setIdHotel(1);
		hotel1.setNombre("Gran Hotel Bali");
		hotel1.setDireccion("Calle Luis Prendes 4");
		hotel1.setLocalidad("Benidorm");
		hotel1.setCategoria(Categoria.STARS_5);
		hotel1.setReservas(null);
		hotel1.setHabitaciones(habitacionesHotel1);
		hotelesDAO.crearHotel(hotel1);
		
		// prueba empieza aqui
		
		LocalDateTime fechaRealizacion = LocalDateTime.parse("2026-10-30T11:55");
		LocalDate fechaEntrada = LocalDate.parse("2026-11-28");
		LocalDate fechaSalida = LocalDate.parse("2026-11-29");
		
		Habitacion habitacion2 = new Habitacion();
		habitacion2.setIdHabitacion(50);
		habitacion2.setPrecioPorNoche(80.0);
		habitacion2.setExistentes(10);
		habitacion2.setTipo(TipoHabitacion.SUITE);
		
		ReservaHabitacion reservaHabitacion = new ReservaHabitacion();
		reservaHabitacion.setHabitacion(habitacion2);
		reservaHabitacion.setNumHabitaciones(2);
		reservaHabitacion.setPrecioPorHabitacion(160.0);
		List<ReservaHabitacion> reservasHabitaciones = new ArrayList<ReservaHabitacion>();
		reservasHabitaciones.add(reservaHabitacion);
		
		Reserva reserva = copyReserva(reserva1);
		reserva.setFechaRealizacion(fechaRealizacion);
		reserva.setFechaEntrada(fechaEntrada);
		reserva.setFechaSalida(fechaSalida);
		reserva.setDatosCliente(cliente1);
		reserva.setDatosPago(tarjeta1);
		reserva.setReservasHabitacion(reservasHabitaciones);
		
		reservasDAO.crearReserva(reserva);
		String mensaje = "Operación " + num + " ejecutada con éxito.";
		FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
		return "error.xhtml";
	}
	
	/**
	 * Test U1:
	 * Pasan un objeto nulo como parámetro
	 */
	/*
	 * NO FUNCIONA CON NADA
	 * SALTA EJBException EN OTRO HILO (?)
	 */
	public String operacion6() {
		int num = 6;
		initData();
		
		List<Habitacion> habitacionesHotel1 = new ArrayList<Habitacion>();
		habitacionesHotel1.add(habitacion1);
		
		Hotel hotel1 = new Hotel();
		hotel1.setIdHotel(1);
		hotel1.setNombre("Gran Hotel Bali");
		hotel1.setDireccion("Calle Luis Prendes 4");
		hotel1.setLocalidad("Benidorm");
		hotel1.setCategoria(Categoria.STARS_5);
		hotel1.setReservas(null);
		hotel1.setHabitaciones(habitacionesHotel1);
		hotelesDAO.crearHotel(hotel1);
		
		// prueba empieza aqui
		
		Reserva reserva = null;
		
		reservasDAO.crearReserva(reserva);
		String mensaje = "Operación " + num + " ejecutada con éxito.";
		FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
		return "error.xhtml";
	}
	
	/**
	 * Metodo auxiliar para hacer una copia en memoria de un objeto de reserva
	 * @param reserva el objeto de reserva que se desea clonar
	 * @return el objeto de reserva clonado
	 */
	public static Reserva copyReserva(Reserva reserva) {
		Reserva reservaCopy = new Reserva();
		reservaCopy.setIdReserva(reserva.getIdReserva());
		reservaCopy.setFechaRealizacion(reserva.getFechaRealizacion());
		reservaCopy.setFechaEntrada(reserva.getFechaEntrada());
		reservaCopy.setFechaSalida(reserva.getFechaSalida());
		reservaCopy.setDatosCliente(reserva.getDatosCliente());
		reservaCopy.setDatosPago(reserva.getDatosPago());
		
		if (reserva.getReservasHabitacion() == null) {
			reservaCopy.setReservasHabitacion(null);
		} else {
			reservaCopy.setReservasHabitacion(new ArrayList<>(reserva.getReservasHabitacion()));
		}
		
		return reservaCopy;
	}
}
