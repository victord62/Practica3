package uchoteles.business;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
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

@Singleton
@Startup
public class GestionDatos {
	
	public static final boolean DATOS_EJEMPLO = true;
	
	@EJB
	private IHotelesDAO hotelesDAO;
	
	@EJB
	private IReservasDAO reservasDAO;
	
	@PostConstruct
	public void inicializar() {
		if (DATOS_EJEMPLO) {
			inicializarDatos();
		}
	}
	
	public void borrarDatos() {
		List<Hotel> hoteles = hotelesDAO.hoteles();
		for (Hotel hotel : hoteles) {
			hotelesDAO.eliminarHotel(hotel);
		}
	}
	
	private void inicializarDatos() {
		Habitacion habitacion1 = new Habitacion();
		habitacion1.setIdHabitacion(1);
		habitacion1.setPrecioPorNoche(550.0);
		habitacion1.setExistentes(10);
		habitacion1.setTipo(TipoHabitacion.SUITE);
		
		Habitacion habitacion2 = new Habitacion();
		habitacion2.setIdHabitacion(2);
		habitacion2.setPrecioPorNoche(350.0);
		habitacion2.setExistentes(16);
		habitacion2.setTipo(TipoHabitacion.JUNIOR_SUITE);
		
		Habitacion habitacion3 = new Habitacion();
		habitacion3.setIdHabitacion(3);
		habitacion3.setPrecioPorNoche(200.0);
		habitacion3.setExistentes(30);
		habitacion3.setTipo(TipoHabitacion.DOBLE);
		
		List<Habitacion> habitacionesHotel1 = new ArrayList<Habitacion>();
		habitacionesHotel1.add(habitacion1);
		habitacionesHotel1.add(habitacion2);
		habitacionesHotel1.add(habitacion3);
		
		Hotel hotel1 = new Hotel();
		hotel1.setIdHotel(1);
		hotel1.setNombre("Gran Hotel Bali");
		hotel1.setDireccion("Calle Luis Prendes 4");
		hotel1.setLocalidad("Benidorm");
		hotel1.setCategoria(Categoria.STARS_5);
		hotel1.setReservas(null);
		hotel1.setHabitaciones(habitacionesHotel1);
		hotelesDAO.crearHotel(hotel1);
		
		Habitacion habitacion4 = new Habitacion();
		habitacion4.setIdHabitacion(4);
		habitacion4.setPrecioPorNoche(460.0);
		habitacion4.setExistentes(8);
		habitacion4.setTipo(TipoHabitacion.SUITE);
		
		Habitacion habitacion5 = new Habitacion();
		habitacion5.setIdHabitacion(5);
		habitacion5.setPrecioPorNoche(330.0);
		habitacion5.setExistentes(12);
		habitacion5.setTipo(TipoHabitacion.JUNIOR_SUITE);
		
		Habitacion habitacion6 = new Habitacion();
		habitacion6.setIdHabitacion(6);
		habitacion6.setPrecioPorNoche(120.0);
		habitacion6.setExistentes(24);
		habitacion6.setTipo(TipoHabitacion.DOBLE);
		
		List<Habitacion> habitacionesHotel2 = new ArrayList<Habitacion>();
		habitacionesHotel2.add(habitacion4);
		habitacionesHotel2.add(habitacion5);
		habitacionesHotel2.add(habitacion6);
		
		Hotel hotel2 = new Hotel();
		hotel2.setIdHotel(2);
		hotel2.setNombre("Hotel Gold Arcos");
		hotel2.setDireccion("Calle de Lepanto 24");
		hotel2.setLocalidad("Benidorm");
		hotel2.setCategoria(Categoria.STARS_4);
		hotel2.setReservas(null);
		hotel2.setHabitaciones(habitacionesHotel2);
		hotelesDAO.crearHotel(hotel2);
		
		Habitacion habitacion7 = new Habitacion();
		habitacion7.setIdHabitacion(7);
		habitacion7.setPrecioPorNoche(500.0);
		habitacion7.setExistentes(5);
		habitacion7.setTipo(TipoHabitacion.SUITE);
		
		Habitacion habitacion8 = new Habitacion();
		habitacion8.setIdHabitacion(8);
		habitacion8.setPrecioPorNoche(250.0);
		habitacion8.setExistentes(11);
		habitacion8.setTipo(TipoHabitacion.DOBLE);
		
		Habitacion habitacion9 = new Habitacion();
		habitacion9.setIdHabitacion(9);
		habitacion9.setPrecioPorNoche(125.0);
		habitacion9.setExistentes(16);
		habitacion9.setTipo(TipoHabitacion.INDIVIDUAL);
		
		List<Habitacion> habitacionesHotel3 = new ArrayList<Habitacion>();
		habitacionesHotel3.add(habitacion7);
		habitacionesHotel3.add(habitacion8);
		habitacionesHotel3.add(habitacion9);
		
		Hotel hotel3 = new Hotel();
		hotel3.setIdHotel(3);
		hotel3.setNombre("Villa del Mar Hotel");
		hotel3.setDireccion("Avenida de la Armada Española 1");
		hotel3.setLocalidad("Benidorm");
		hotel3.setCategoria(Categoria.STARS_5);
		hotel3.setReservas(null);
		hotel3.setHabitaciones(habitacionesHotel3);
		hotelesDAO.crearHotel(hotel3);
		
		Habitacion habitacion10 = new Habitacion();
		habitacion10.setIdHabitacion(10);
		habitacion10.setPrecioPorNoche(360.0);
		habitacion10.setExistentes(2);
		habitacion10.setTipo(TipoHabitacion.SUITE);
		
		Habitacion habitacion11 = new Habitacion();
		habitacion11.setIdHabitacion(11);
		habitacion11.setPrecioPorNoche(180.0);
		habitacion11.setExistentes(14);
		habitacion11.setTipo(TipoHabitacion.DOBLE);
		
		Habitacion habitacion12 = new Habitacion();
		habitacion12.setIdHabitacion(12);
		habitacion12.setPrecioPorNoche(80.0);
		habitacion12.setExistentes(9);
		habitacion12.setTipo(TipoHabitacion.INDIVIDUAL);
		
		List<Habitacion> habitacionesHotel4 = new ArrayList<Habitacion>();
		habitacionesHotel4.add(habitacion10);
		habitacionesHotel4.add(habitacion11);
		habitacionesHotel4.add(habitacion12);
		
		Hotel hotel4 = new Hotel();
		hotel4.setIdHotel(4);
		hotel4.setNombre("Hotel Villa Jerez");
		hotel4.setDireccion("Avenida de la Cruz Roja 7");
		hotel4.setLocalidad("Jerez de la Frontera");
		hotel4.setCategoria(Categoria.STARS_5);
		hotel4.setReservas(null);
		hotel4.setHabitaciones(habitacionesHotel4);
		hotelesDAO.crearHotel(hotel4);
		
		Habitacion habitacion13 = new Habitacion();
		habitacion13.setIdHabitacion(13);
		habitacion13.setPrecioPorNoche(90.0);
		habitacion13.setExistentes(6);
		habitacion13.setTipo(TipoHabitacion.DOBLE);
		
		Habitacion habitacion14 = new Habitacion();
		habitacion14.setIdHabitacion(14);
		habitacion14.setPrecioPorNoche(55.0);
		habitacion14.setExistentes(8);
		habitacion14.setTipo(TipoHabitacion.INDIVIDUAL);
		
		List<Habitacion> habitacionesHotel5 = new ArrayList<Habitacion>();
		habitacionesHotel5.add(habitacion13);
		habitacionesHotel5.add(habitacion14);
		
		Hotel hotel5 = new Hotel();
		hotel5.setIdHotel(5);
		hotel5.setNombre("Hotel Trafalgar");
		hotel5.setDireccion("Calle Corredera 58");
		hotel5.setLocalidad("Jerez de la Frontera");
		hotel5.setCategoria(Categoria.STARS_3);
		hotel5.setReservas(null);
		hotel5.setHabitaciones(habitacionesHotel5);
		hotelesDAO.crearHotel(hotel5);
		
		Habitacion habitacion15 = new Habitacion();
		habitacion15.setIdHabitacion(15);
		habitacion15.setPrecioPorNoche(140.0);
		habitacion15.setExistentes(3);
		habitacion15.setTipo(TipoHabitacion.DOBLE);
		
		Habitacion habitacion16 = new Habitacion();
		habitacion16.setIdHabitacion(16);
		habitacion16.setPrecioPorNoche(75.0);
		habitacion16.setExistentes(2);
		habitacion16.setTipo(TipoHabitacion.INDIVIDUAL);
		
		List<Habitacion> habitacionesHotel6 = new ArrayList<Habitacion>();
		habitacionesHotel6.add(habitacion15);
		habitacionesHotel6.add(habitacion16);
		
		Hotel hotel6 = new Hotel();
		hotel6.setIdHotel(6);
		hotel6.setNombre("Posada de San José");
		hotel6.setDireccion("Ronda Julián Romero 4");
		hotel6.setLocalidad("Cuenca");
		hotel6.setCategoria(Categoria.STARS_2);
		hotel6.setReservas(null);
		hotel6.setHabitaciones(habitacionesHotel6);
		hotelesDAO.crearHotel(hotel6);
		
		Habitacion habitacion17 = new Habitacion();
		habitacion17.setIdHabitacion(17);
		habitacion17.setPrecioPorNoche(1250.0);
		habitacion17.setExistentes(1);
		habitacion17.setTipo(TipoHabitacion.SUITE);
		
		List<Habitacion> habitacionesHotel7 = new ArrayList<Habitacion>();
		habitacionesHotel7.add(habitacion17);
		
		Hotel hotel7 = new Hotel();
		hotel7.setIdHotel(7);
		hotel7.setNombre("Hotel Caserío Aldeallana");
		hotel7.setDireccion("Carretera Nacional 110 Km. 210,5");
		hotel7.setLocalidad("Valdeprados");
		hotel7.setCategoria(Categoria.STARS_3);
		hotel7.setReservas(null);
		hotel7.setHabitaciones(habitacionesHotel7);
		hotelesDAO.crearHotel(hotel7);
		
		DatosCliente cliente1 = new DatosCliente();
		cliente1.setDni("12345678D");
		cliente1.setNombre("Marta");
		cliente1.setPrimerApellido("Arroyo");
		cliente1.setSegundoApellido("Garcia");
		cliente1.setEmail("mar@telefonica.net");
		
		DatosPago tarjeta1 = new DatosPago();
		tarjeta1.setNumTarjeta("91722");
		tarjeta1.setCvc("930");
		tarjeta1.setMesCaducidad(7);
		tarjeta1.setAnhoCaducidad(2030);
		tarjeta1.setTipo(TipoTarjeta.DEBITO);
		tarjeta1.setProveedor(ProveedorTarjeta.MASTERCARD);
		
		LocalDateTime fechaRealizacion = LocalDateTime.parse("2026-10-26T11:55");
		LocalDate fechaEntrada = LocalDate.parse("2026-12-18");
		LocalDate fechaSalida = LocalDate.parse("2027-03-12");
		ReservaHabitacion reservaHabitacion1 = new ReservaHabitacion();
		reservaHabitacion1.setHabitacion(habitacion17);
		reservaHabitacion1.setNumHabitaciones(1);
		reservaHabitacion1.setPrecioPorHabitacion(1250.0);
		List<ReservaHabitacion> reservasHabitaciones1 = new ArrayList<ReservaHabitacion>();
		reservasHabitaciones1.add(reservaHabitacion1);
		
		Reserva reserva1 = new Reserva();
		reserva1.setIdReserva(4);
		reserva1.setFechaRealizacion(fechaRealizacion);
		reserva1.setFechaEntrada(fechaEntrada);
		reserva1.setFechaSalida(fechaSalida);
		reserva1.setReservasHabitacion(reservasHabitaciones1);
		reserva1.setDatosCliente(cliente1);
		reserva1.setDatosPago(tarjeta1);
		reservasDAO.crearReserva(reserva1);
		
		List<Reserva> reservas1 = new ArrayList<Reserva>();
		reservas1.add(reserva1);
		hotel7.setReservas(reservas1);
		hotelesDAO.modificarHotel(hotel7);
	}
}
