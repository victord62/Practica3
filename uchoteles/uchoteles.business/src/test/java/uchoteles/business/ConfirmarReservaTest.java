package uchoteles.business;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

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
import uchoteles.common.exceptions.DataAccessException;
import uchoteles.common.exceptions.InvalidDataException;
import uchoteles.common.exceptions.InvalidOperationException;
import uchoteles.common.interfaces.IHotelesDAO;
import uchoteles.common.interfaces.IReservasDAO;

/**
 * Clase de prueba para el metodo GestionReservas.confirmarReserva().
 * Vease el informe del plan de pruebas para mas detalles.
 */
public class ConfirmarReservaTest {
	
	private GestionReservas sut;
	private IReservasDAO mockReservasDAO;
	private IHotelesDAO mockHotelesDAO;
	private MockedStatic<LocalDateTime> mockFecha;
	
	private static DatosCliente cliente1;
	private static DatosPago tarjeta1;
	private static Habitacion habitacion1;
	private static Habitacion habitacion2;
	private static Hotel hotel1;
	private static Reserva reserva1;
	
	/**
	 * Metodo para inicializar los datos comunes entre pruebas
	 */
	@BeforeAll
	public static void initData() {
		cliente1 = new DatosCliente();
		cliente1.setDni("12345678D");
		cliente1.setNombre("Marta");
		cliente1.setPrimerApellido("Arroyo");
		cliente1.setSegundoApellido("Garcia");
		cliente1.setEmail("mar@telefonica.net");
		
		tarjeta1 = new DatosPago();
		tarjeta1.setNumTarjeta("91722007");
		tarjeta1.setCvc("930");
		tarjeta1.setMesCaducidad(10);
		tarjeta1.setAnhoCaducidad(2026);
		tarjeta1.setTipo(TipoTarjeta.DEBITO);
		tarjeta1.setProveedor(ProveedorTarjeta.MASTERCARD);
		
		habitacion1 = new Habitacion();
		habitacion1.setIdHabitacion(1);
		habitacion1.setPrecioPorNoche(90.0);
		habitacion1.setExistentes(10);
		habitacion1.setTipo(TipoHabitacion.DOBLE);
		
		habitacion2 = new Habitacion();
		habitacion2.setIdHabitacion(2);
		habitacion2.setPrecioPorNoche(240.0);
		habitacion2.setExistentes(3);
		habitacion2.setTipo(TipoHabitacion.SUITE);
		
		hotel1 = new Hotel();
		hotel1.setIdHotel(1);
		hotel1.setNombre("Gran Hotel Bali");
		hotel1.setDireccion("Calle Luis Prendes 4");
		hotel1.setLocalidad("Benidorm");
		hotel1.setCategoria(Categoria.STARS_5);
		hotel1.setReservas(null);
		hotel1.setHabitaciones(null);
		
		LocalDateTime fechaRealizacion = LocalDateTime.parse("2026-10-26T11:50");
		LocalDate fechaEntrada = LocalDate.parse("2026-11-11");
		LocalDate fechaSalida = LocalDate.parse("2026-11-12");
		ReservaHabitacion reservaHabitacion = new ReservaHabitacion();
		reservaHabitacion.setHabitacion(habitacion1);
		reservaHabitacion.setNumHabitaciones(2);
		reservaHabitacion.setPrecioPorHabitacion(90.0);
		List<ReservaHabitacion> reservasHabitaciones = new ArrayList<ReservaHabitacion>();
		reservasHabitaciones.add(reservaHabitacion);
		
		reserva1 = new Reserva();
		reserva1.setIdReserva(4);
		reserva1.setFechaRealizacion(fechaRealizacion);
		reserva1.setFechaEntrada(fechaEntrada);
		reserva1.setFechaSalida(fechaSalida);
		reserva1.setReservasHabitacion(reservasHabitaciones);
		reserva1.setDatosCliente(null);
		reserva1.setDatosPago(null);
	}
	
	/**
	 * Metodo para preparar el sistema bajo prueba y los mocks necesarios
	 */
	@BeforeEach
	public void initTest() {
		sut = new GestionReservas();
		mockReservasDAO = mock(IReservasDAO.class);
		mockHotelesDAO = mock(IHotelesDAO.class);
		
		try {
			Field campoReservasDAO = GestionReservas.class.getDeclaredField("reservasDAO");
			campoReservasDAO.setAccessible(true);
			campoReservasDAO.set(sut, mockReservasDAO);
			
			Field campoHotelesDAO = GestionReservas.class.getDeclaredField("hotelesDAO");
			campoHotelesDAO.setAccessible(true);
			campoHotelesDAO.set(sut, mockHotelesDAO);
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		LocalDateTime fechaTest = LocalDateTime.parse("2026-10-26T12:00");
		mockFecha = Mockito.mockStatic(LocalDateTime.class, Mockito.CALLS_REAL_METHODS);
		mockFecha.when(() -> LocalDateTime.now()).thenReturn(fechaTest);
	}
	
	/**
	 * Metodo para cerrar los recursos pertinentes despues de cada prueba
	 */
	@AfterEach
	void endTest() {
		if (mockFecha != null) {
			mockFecha.close();
		}
	}
	
	/**
	 * Test U2.1:
	 * Reserva existe
	 * Tecnica AVL: Se realiza la reserva justo en el ultimo minuto del plazo permitido
	 * Tecnica AVL: Se realiza la reserva con una tarjeta que justo va a caducar el mes que viene
	 */
	@Test
	public void testU2_01_reservaExiste() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		List<Reserva> reservasHotel = new ArrayList<Reserva>();
		reservasHotel.add(reserva1);
		List<Habitacion> habitacionesHotel = new ArrayList<Habitacion>();
		habitacionesHotel.add(habitacion1);
		habitacionesHotel.add(habitacion2);
		Hotel hotelCompleto1 = copyHotel(hotel1);
		hotelCompleto1.setReservas(reservasHotel);
		hotelCompleto1.setHabitaciones(habitacionesHotel);
		
		when(mockHotelesDAO.hotel(hotel1.getIdHotel())).thenReturn(hotelCompleto1);
		when(mockReservasDAO.reserva(reservaCompleta1.getIdReserva())).thenReturn(reserva1);
		when(mockReservasDAO.modificarReserva(reservaCompleta1)).thenReturn(reservaCompleta1);
		assertEquals(sut.confirmarReserva(reservaCompleta1, hotel1), reservaCompleta1);
		
		verify(mockHotelesDAO, times(1)).hotel(hotel1.getIdHotel());
		verify(mockHotelesDAO, never()).crearHotel(any());
		verify(mockHotelesDAO, never()).modificarHotel(any());
		verify(mockHotelesDAO, never()).eliminarHotel(any());
		verify(mockReservasDAO, times(1)).reserva(reservaCompleta1.getIdReserva());
		verify(mockReservasDAO, times(1)).modificarReserva(reservaCompleta1);
		verify(mockReservasDAO, never()).crearReserva(any());
		verify(mockReservasDAO, never()).eliminarReserva(any());
	}
	
	/**
	 * Test U2.2:
	 * Reserva no existe
	 */
	@Test
	public void testU2_02_reservaNoExiste() {
		LocalDateTime fechaRealizacion = LocalDateTime.parse("2026-10-15T12:30");
		LocalDate fechaEntrada = LocalDate.parse("2026-11-17");
		LocalDate fechaSalida = LocalDate.parse("2026-10-18");
		ReservaHabitacion reservaHabitacion = new ReservaHabitacion();
		reservaHabitacion.setHabitacion(habitacion1);
		reservaHabitacion.setNumHabitaciones(4);
		reservaHabitacion.setPrecioPorHabitacion(90.0);
		List<ReservaHabitacion> reservasHabitaciones = new ArrayList<ReservaHabitacion>();
		reservasHabitaciones.add(reservaHabitacion);
		
		Reserva reservaCompleta2 = new Reserva();
		reservaCompleta2.setIdReserva(8);
		reservaCompleta2.setFechaRealizacion(fechaRealizacion);
		reservaCompleta2.setFechaEntrada(fechaEntrada);
		reservaCompleta2.setFechaSalida(fechaSalida);
		reservaCompleta2.setReservasHabitacion(reservasHabitaciones);
		reservaCompleta2.setDatosCliente(cliente1);
		reservaCompleta2.setDatosPago(tarjeta1);
		
		List<Reserva> reservasHotel = new ArrayList<Reserva>();
		List<Habitacion> habitacionesHotel = new ArrayList<Habitacion>();
		habitacionesHotel.add(habitacion1);
		habitacionesHotel.add(habitacion2);
		Hotel hotelCompleto1 = copyHotel(hotel1);
		hotelCompleto1.setReservas(reservasHotel);
		hotelCompleto1.setHabitaciones(habitacionesHotel);
		
		when(mockHotelesDAO.hotel(hotel1.getIdHotel())).thenReturn(hotelCompleto1);
		when(mockReservasDAO.reserva(reservaCompleta2.getIdReserva())).thenReturn(null);
		assertEquals(sut.confirmarReserva(reservaCompleta2, hotel1), null);
		
		verify(mockHotelesDAO, times(1)).hotel(hotel1.getIdHotel());
		verify(mockHotelesDAO, never()).crearHotel(any());
		verify(mockHotelesDAO, never()).modificarHotel(any());
		verify(mockHotelesDAO, never()).eliminarHotel(any());
		verify(mockReservasDAO, times(1)).reserva(reservaCompleta2.getIdReserva());
		verify(mockReservasDAO, never()).modificarReserva(any());
		verify(mockReservasDAO, never()).crearReserva(any());
		verify(mockReservasDAO, never()).eliminarReserva(any());
	}
	
	/**
	 * Test U2.3:
	 * La reserva no esta asociada al hotel indicado
	 */
	@Test
	public void testU2_03_reservaHotelIncorrecto() {
		Hotel hotel2 = new Hotel();
		hotel2.setIdHotel(2);
		hotel2.setNombre("Hotel Gold Arcos");
		hotel2.setDireccion("Calle de Lepanto 24");
		hotel2.setLocalidad("Benidorm");
		hotel2.setCategoria(Categoria.STARS_4);
		hotel2.setReservas(null);
		hotel2.setHabitaciones(null);
		
		Reserva reservaCompleta1 = copyReserva(reserva1);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		List<Reserva> reservasHotel = new ArrayList<Reserva>();
		List<Habitacion> habitacionesHotel = new ArrayList<Habitacion>();
		Hotel hotelCompleto2 = copyHotel(hotel2);
		hotelCompleto2.setReservas(reservasHotel);
		hotelCompleto2.setHabitaciones(habitacionesHotel);
		
		when(mockHotelesDAO.hotel(hotel2.getIdHotel())).thenReturn(hotelCompleto2);
		when(mockReservasDAO.reserva(reservaCompleta1.getIdReserva())).thenReturn(reserva1);
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel2));
		
		verify(mockHotelesDAO, times(1)).hotel(hotel2.getIdHotel());
		verify(mockHotelesDAO, never()).crearHotel(any());
		verify(mockHotelesDAO, never()).modificarHotel(any());
		verify(mockHotelesDAO, never()).eliminarHotel(any());
		verify(mockReservasDAO, times(1)).reserva(reservaCompleta1.getIdReserva());
		verify(mockReservasDAO, never()).modificarReserva(any());
		verify(mockReservasDAO, never()).crearReserva(any());
		verify(mockReservasDAO, never()).eliminarReserva(any());
	}
	
	/**
	 * Test U2.4:
	 * La reserva ya fue confirmada anteriormente
	 */
	@Test
	public void testU2_04_reservaYaConfirmada() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		List<Reserva> reservasHotel = new ArrayList<Reserva>();
		reservasHotel.add(reservaCompleta1);
		List<Habitacion> habitacionesHotel = new ArrayList<Habitacion>();
		habitacionesHotel.add(habitacion1);
		habitacionesHotel.add(habitacion2);
		Hotel hotelCompleto1 = copyHotel(hotel1);
		hotelCompleto1.setReservas(reservasHotel);
		hotelCompleto1.setHabitaciones(habitacionesHotel);
		
		when(mockHotelesDAO.hotel(hotel1.getIdHotel())).thenReturn(hotelCompleto1);
		when(mockReservasDAO.reserva(reservaCompleta1.getIdReserva())).thenReturn(reservaCompleta1);
		assertThrows(InvalidOperationException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verify(mockHotelesDAO, times(1)).hotel(hotel1.getIdHotel());
		verify(mockHotelesDAO, never()).crearHotel(any());
		verify(mockHotelesDAO, never()).modificarHotel(any());
		verify(mockHotelesDAO, never()).eliminarHotel(any());
		verify(mockReservasDAO, times(1)).reserva(reservaCompleta1.getIdReserva());
		verify(mockReservasDAO, never()).modificarReserva(any());
		verify(mockReservasDAO, never()).crearReserva(any());
		verify(mockReservasDAO, never()).eliminarReserva(any());
	}
	
	/**
	 * Test U2.5:
	 * El plazo para confirmar la reserva fue excedido
	 * Tecnica AVL: El plazo fue excedido justo en el minuto actual
	 */
	@Test
	public void testU2_05_reservaPlazoExcedido() {
		LocalDateTime fechaRealizacion2 = LocalDateTime.parse("2026-10-26T11:49");
		Reserva reserva2 = copyReserva(reserva1);
		reserva2.setFechaRealizacion(fechaRealizacion2);
		
		Reserva reservaCompleta2 = copyReserva(reserva2);
		reservaCompleta2.setDatosCliente(cliente1);
		reservaCompleta2.setDatosPago(tarjeta1);
		
		List<Reserva> reservasHotel = new ArrayList<Reserva>();
		reservasHotel.add(reserva2);
		List<Habitacion> habitacionesHotel = new ArrayList<Habitacion>();
		habitacionesHotel.add(habitacion1);
		habitacionesHotel.add(habitacion2);
		Hotel hotelCompleto1 = copyHotel(hotel1);
		hotelCompleto1.setReservas(reservasHotel);
		hotelCompleto1.setHabitaciones(habitacionesHotel);
		
		when(mockHotelesDAO.hotel(hotel1.getIdHotel())).thenReturn(hotelCompleto1);
		when(mockReservasDAO.reserva(reservaCompleta2.getIdReserva())).thenReturn(reserva2);
		assertThrows(InvalidOperationException.class, () -> sut.confirmarReserva(reservaCompleta2, hotel1));
		
		verify(mockHotelesDAO, times(1)).hotel(hotel1.getIdHotel());
		verify(mockHotelesDAO, never()).crearHotel(any());
		verify(mockHotelesDAO, never()).modificarHotel(any());
		verify(mockHotelesDAO, never()).eliminarHotel(any());
		verify(mockReservasDAO, times(1)).reserva(reservaCompleta2.getIdReserva());
		verify(mockReservasDAO, never()).modificarReserva(any());
		verify(mockReservasDAO, never()).crearReserva(any());
		verify(mockReservasDAO, never()).eliminarReserva(any());
	}
	
	/**
	 * Test U2.6:
	 * Se ha modificado la lista de habitaciones previamente establecidas con la reserva
	 */
	@Test
	public void testU2_06_reservaModificadasHabitaciones() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta1);
		ReservaHabitacion reservaHabitacion = new ReservaHabitacion();
		reservaHabitacion.setHabitacion(habitacion2);
		reservaHabitacion.setNumHabitaciones(3);
		reservaHabitacion.setPrecioPorHabitacion(240.0);
		List<ReservaHabitacion> reservasHabitaciones = new ArrayList<ReservaHabitacion>();
		reservasHabitaciones.add(reservaHabitacion);
		reservaCompleta1.setReservasHabitacion(reservasHabitaciones);
		
		List<Reserva> reservasHotel = new ArrayList<Reserva>();
		reservasHotel.add(reserva1);
		List<Habitacion> habitacionesHotel = new ArrayList<Habitacion>();
		habitacionesHotel.add(habitacion1);
		habitacionesHotel.add(habitacion2);
		Hotel hotelCompleto1 = copyHotel(hotel1);
		hotelCompleto1.setReservas(reservasHotel);
		hotelCompleto1.setHabitaciones(habitacionesHotel);
		
		when(mockHotelesDAO.hotel(hotel1.getIdHotel())).thenReturn(hotelCompleto1);
		when(mockReservasDAO.reserva(reservaCompleta1.getIdReserva())).thenReturn(reserva1);
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verify(mockHotelesDAO, times(1)).hotel(hotel1.getIdHotel());
		verify(mockHotelesDAO, never()).crearHotel(any());
		verify(mockHotelesDAO, never()).modificarHotel(any());
		verify(mockHotelesDAO, never()).eliminarHotel(any());
		verify(mockReservasDAO, times(1)).reserva(reservaCompleta1.getIdReserva());
		verify(mockReservasDAO, never()).modificarReserva(any());
		verify(mockReservasDAO, never()).crearReserva(any());
		verify(mockReservasDAO, never()).eliminarReserva(any());
	}
	
	/**
	 * Test U2.7:
	 * Se ha modificado el identificador previamente establecido con la reserva
	 */
	@Test
	public void testU2_07_reservaModificadaIdentificador() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta1);
		reservaCompleta1.setIdReserva(5);
		
		List<Reserva> reservasHotel = new ArrayList<Reserva>();
		reservasHotel.add(reserva1);
		List<Habitacion> habitacionesHotel = new ArrayList<Habitacion>();
		habitacionesHotel.add(habitacion1);
		habitacionesHotel.add(habitacion2);
		Hotel hotelCompleto1 = copyHotel(hotel1);
		hotelCompleto1.setReservas(reservasHotel);
		hotelCompleto1.setHabitaciones(habitacionesHotel);
		
		when(mockHotelesDAO.hotel(hotel1.getIdHotel())).thenReturn(hotelCompleto1);
		when(mockReservasDAO.reserva(reservaCompleta1.getIdReserva())).thenReturn(reserva1);
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verify(mockHotelesDAO, times(1)).hotel(hotel1.getIdHotel());
		verify(mockHotelesDAO, never()).crearHotel(any());
		verify(mockHotelesDAO, never()).modificarHotel(any());
		verify(mockHotelesDAO, never()).eliminarHotel(any());
		verify(mockReservasDAO, times(1)).reserva(reservaCompleta1.getIdReserva());
		verify(mockReservasDAO, never()).modificarReserva(any());
		verify(mockReservasDAO, never()).crearReserva(any());
		verify(mockReservasDAO, never()).eliminarReserva(any());
	}
	
	/**
	 * Test U2.8:
	 * Se ha modificado la fecha de realizacion previamente establecida con la reserva
	 */
	@Test
	public void testU2_08_reservaModificadaFechaRealizacion() {
		LocalDateTime fechaRealizacion2 = LocalDateTime.parse("2026-10-25T16:30");
		Reserva reservaCompleta1 = copyReserva(reserva1);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta1);
		reservaCompleta1.setFechaRealizacion(fechaRealizacion2);
		
		List<Reserva> reservasHotel = new ArrayList<Reserva>();
		reservasHotel.add(reserva1);
		List<Habitacion> habitacionesHotel = new ArrayList<Habitacion>();
		habitacionesHotel.add(habitacion1);
		habitacionesHotel.add(habitacion2);
		Hotel hotelCompleto1 = copyHotel(hotel1);
		hotelCompleto1.setReservas(reservasHotel);
		hotelCompleto1.setHabitaciones(habitacionesHotel);
		
		when(mockHotelesDAO.hotel(hotel1.getIdHotel())).thenReturn(hotelCompleto1);
		when(mockReservasDAO.reserva(reservaCompleta1.getIdReserva())).thenReturn(reserva1);
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verify(mockHotelesDAO, times(1)).hotel(hotel1.getIdHotel());
		verify(mockHotelesDAO, never()).crearHotel(any());
		verify(mockHotelesDAO, never()).modificarHotel(any());
		verify(mockHotelesDAO, never()).eliminarHotel(any());
		verify(mockReservasDAO, times(1)).reserva(reservaCompleta1.getIdReserva());
		verify(mockReservasDAO, never()).modificarReserva(any());
		verify(mockReservasDAO, never()).crearReserva(any());
		verify(mockReservasDAO, never()).eliminarReserva(any());
	}
	
	/**
	 * Test U2.9:
	 * Se ha modificado la fecha de entrada previamente establecida con la reserva
	 */
	@Test
	public void testU2_09_reservaModificadaFechaEntrada() {
		LocalDate fechaEntrada2 = LocalDate.parse("2026-11-10");
		Reserva reservaCompleta1 = copyReserva(reserva1);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta1);
		reservaCompleta1.setFechaEntrada(fechaEntrada2);
		
		List<Reserva> reservasHotel = new ArrayList<Reserva>();
		reservasHotel.add(reserva1);
		List<Habitacion> habitacionesHotel = new ArrayList<Habitacion>();
		habitacionesHotel.add(habitacion1);
		habitacionesHotel.add(habitacion2);
		Hotel hotelCompleto1 = copyHotel(hotel1);
		hotelCompleto1.setReservas(reservasHotel);
		hotelCompleto1.setHabitaciones(habitacionesHotel);
		
		when(mockHotelesDAO.hotel(hotel1.getIdHotel())).thenReturn(hotelCompleto1);
		when(mockReservasDAO.reserva(reservaCompleta1.getIdReserva())).thenReturn(reserva1);
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verify(mockHotelesDAO, times(1)).hotel(hotel1.getIdHotel());
		verify(mockHotelesDAO, never()).crearHotel(any());
		verify(mockHotelesDAO, never()).modificarHotel(any());
		verify(mockHotelesDAO, never()).eliminarHotel(any());
		verify(mockReservasDAO, times(1)).reserva(reservaCompleta1.getIdReserva());
		verify(mockReservasDAO, never()).modificarReserva(any());
		verify(mockReservasDAO, never()).crearReserva(any());
		verify(mockReservasDAO, never()).eliminarReserva(any());
	}
	
	/**
	 * Test U2.10:
	 * Se ha modificado la fecha de salida previamente establecida con la reserva
	 */
	@Test
	public void testU2_10_reservaModificadaFechaSalida() {
		LocalDate fechaSalida2 = LocalDate.parse("2026-11-13");
		Reserva reservaCompleta1 = copyReserva(reserva1);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta1);
		reservaCompleta1.setFechaSalida(fechaSalida2);
		
		List<Reserva> reservasHotel = new ArrayList<Reserva>();
		reservasHotel.add(reserva1);
		List<Habitacion> habitacionesHotel = new ArrayList<Habitacion>();
		habitacionesHotel.add(habitacion1);
		habitacionesHotel.add(habitacion2);
		Hotel hotelCompleto1 = copyHotel(hotel1);
		hotelCompleto1.setReservas(reservasHotel);
		hotelCompleto1.setHabitaciones(habitacionesHotel);
		
		when(mockHotelesDAO.hotel(hotel1.getIdHotel())).thenReturn(hotelCompleto1);
		when(mockReservasDAO.reserva(reservaCompleta1.getIdReserva())).thenReturn(reserva1);
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verify(mockHotelesDAO, times(1)).hotel(hotel1.getIdHotel());
		verify(mockHotelesDAO, never()).crearHotel(any());
		verify(mockHotelesDAO, never()).modificarHotel(any());
		verify(mockHotelesDAO, never()).eliminarHotel(any());
		verify(mockReservasDAO, times(1)).reserva(reservaCompleta1.getIdReserva());
		verify(mockReservasDAO, never()).modificarReserva(any());
		verify(mockReservasDAO, never()).crearReserva(any());
		verify(mockReservasDAO, never()).eliminarReserva(any());
	}
	
	/**
	 * Test U2.11:
	 * La tarjeta asociada a los datos de pago de la reserva ha expirado
	 * Tecnica AVL: La tarjeta ha caducado justo empezando el mes actual
	 */
	@Test
	public void testU2_11_reservaDatosPagoExpirados() {
		DatosPago tarjeta2 = new DatosPago();
		tarjeta2.setNumTarjeta("46621006");
		tarjeta2.setCvc("747");
		tarjeta2.setMesCaducidad(9);
		tarjeta2.setAnhoCaducidad(2026);
		tarjeta2.setTipo(TipoTarjeta.CREDITO);
		tarjeta2.setProveedor(ProveedorTarjeta.VISA);
		
		Reserva reservaCompleta1 = copyReserva(reserva1);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta2);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.12:
	 * Los datos de pago indicados son nulos
	 */
	@Test
	public void testU2_12_reservaDatosPagoNulos() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(null);
		
		assertThrows(IllegalArgumentException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.13:
	 * El cliente indicado es nulo
	 */
	@Test
	public void testU2_13_reservaClienteNulo() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		reservaCompleta1.setDatosCliente(null);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		assertThrows(IllegalArgumentException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.14:
	 * El hotel indicado es nulo
	 */
	@Test
	public void testU2_14_reservaHotelNulo() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		assertThrows(IllegalArgumentException.class, () -> sut.confirmarReserva(reservaCompleta1, null));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.15:
	 * El hotel indicado no existe
	 */
	@Test
	public void testU2_15_reservaHotelInexistente() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		Hotel hotel2 = new Hotel();
		hotel2.setIdHotel(7);
		hotel2.setNombre("Intempo");
		hotel2.setDireccion("Avenida de Colombia, s/n");
		hotel2.setLocalidad("Benidorm");
		hotel2.setCategoria(Categoria.STARS_5);
		hotel2.setReservas(null);
		hotel2.setHabitaciones(null);
		
		when(mockHotelesDAO.hotel(hotel2.getIdHotel())).thenReturn(null);
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel2));
		
		verify(mockHotelesDAO, times(1)).hotel(hotel2.getIdHotel());
		verify(mockHotelesDAO, never()).crearHotel(any());
		verify(mockHotelesDAO, never()).modificarHotel(any());
		verify(mockHotelesDAO, never()).eliminarHotel(any());
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.16:
	 * La reserva indicada es nula
	 */
	@Test
	public void testU2_16_reservaNula() {
		assertThrows(IllegalArgumentException.class, () -> sut.confirmarReserva(null, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.17:
	 * El DNI del cliente es nulo
	 */
	@Test
	public void testU2_17_reservaClienteDNINulo() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosCliente cliente2 = copyCliente(cliente1);
		cliente2.setDni(null);
		reservaCompleta1.setDatosCliente(cliente2);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.18:
	 * El DNI del cliente es una cadena vacia
	 */
	@Test
	public void testU2_18_reservaClienteDNIVacio() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosCliente cliente2 = copyCliente(cliente1);
		cliente2.setDni(" ");
		reservaCompleta1.setDatosCliente(cliente2);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.19:
	 * El DNI del cliente no sigue el formato correcto
	 */
	@Test
	public void testU2_19_reservaClienteDNINoValido() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosCliente cliente2 = copyCliente(cliente1);
		cliente2.setDni("12345678");
		reservaCompleta1.setDatosCliente(cliente2);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.20:
	 * El nombre del cliente es nulo
	 */
	@Test
	public void testU2_20_reservaClienteNombreNulo() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosCliente cliente2 = copyCliente(cliente1);
		cliente2.setNombre(null);
		reservaCompleta1.setDatosCliente(cliente2);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.21:
	 * El nombre del cliente es una cadena vacia
	 */
	@Test
	public void testU2_21_reservaClienteNombreVacio() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosCliente cliente2 = copyCliente(cliente1);
		cliente2.setNombre(" ");
		reservaCompleta1.setDatosCliente(cliente2);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.22:
	 * El nombre del cliente no tiene un formato valido
	 */
	@Test
	public void testU2_22_reservaClienteNombreNoValido() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosCliente cliente2 = copyCliente(cliente1);
		cliente2.setNombre("Гарри");
		reservaCompleta1.setDatosCliente(cliente2);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.23:
	 * El primer apellido del cliente es nulo
	 */
	@Test
	public void testU2_23_reservaClienteApellido1Nulo() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosCliente cliente2 = copyCliente(cliente1);
		cliente2.setPrimerApellido(null);
		reservaCompleta1.setDatosCliente(cliente2);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.24:
	 * El primer apellido del cliente es una cadena vacia
	 */
	@Test
	public void testU2_24_reservaClienteApellido1Vacio() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosCliente cliente2 = copyCliente(cliente1);
		cliente2.setPrimerApellido(" ");
		reservaCompleta1.setDatosCliente(cliente2);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.25:
	 * El primer apellido del cliente no tiene un formato valido
	 */
	@Test
	public void testU2_25_reservaClienteApellido1NoValido() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosCliente cliente2 = copyCliente(cliente1);
		cliente2.setPrimerApellido("Каспаров");
		reservaCompleta1.setDatosCliente(cliente2);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.26:
	 * El segundo apellido del cliente es una cadena vacia
	 */
	@Test
	public void testU2_26_reservaClienteApellido2Vacio() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosCliente cliente2 = copyCliente(cliente1);
		cliente2.setSegundoApellido(" ");
		reservaCompleta1.setDatosCliente(cliente2);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.27:
	 * El segundo apellido del cliente no tiene un formato valido
	 */
	@Test
	public void testU2_27_reservaClienteApellido2NoValido() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosCliente cliente2 = copyCliente(cliente1);
		cliente2.setSegundoApellido("Пажитнов");
		reservaCompleta1.setDatosCliente(cliente2);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.28:
	 * El email del cliente es nulo
	 */
	@Test
	public void testU2_28_reservaClienteEmailNulo() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosCliente cliente2 = copyCliente(cliente1);
		cliente2.setEmail(null);
		reservaCompleta1.setDatosCliente(cliente2);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.29:
	 * El email del cliente es una cadena vacia
	 */
	@Test
	public void testU2_29_reservaClienteEmailVacio() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosCliente cliente2 = copyCliente(cliente1);
		cliente2.setEmail(" ");
		reservaCompleta1.setDatosCliente(cliente2);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.30:
	 * El email del cliente no sigue el formato correcto
	 */
	@Test
	public void testU2_30_reservaClienteEmailNoValido() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosCliente cliente2 = copyCliente(cliente1);
		cliente2.setEmail("mar@telefonica");
		reservaCompleta1.setDatosCliente(cliente2);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.31:
	 * El numero de la tarjeta de pago es nulo
	 */
	@Test
	public void testU2_31_reservaTarjetaNumeroNulo() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosPago tarjeta2 = copyTarjeta(tarjeta1);
		tarjeta2.setNumTarjeta(null);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta2);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.32:
	 * El numero de la tarjeta de pago es una cadena vacia
	 */
	@Test
	public void testU2_32_reservaTarjetaNumeroVacio() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosPago tarjeta2 = copyTarjeta(tarjeta1);
		tarjeta2.setNumTarjeta(" ");
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta2);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.33:
	 * El numero de la tarjeta de pago no sigue el formato correcto
	 */
	@Test
	public void testU2_33_reservaTarjetaNumeroNoValido() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosPago tarjeta2 = copyTarjeta(tarjeta1);
		tarjeta2.setNumTarjeta("66933-234001 98");
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta2);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.34:
	 * El cvc de la tarjeta de pago es nulo
	 */
	@Test
	public void testU2_34_reservaTarjetaCVCNulo() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosPago tarjeta2 = copyTarjeta(tarjeta1);
		tarjeta2.setCvc(null);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta2);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.35:
	 * El cvc de la tarjeta de pago es una cadena vacia
	 */
	@Test
	public void testU2_35_reservaTarjetaCVCVacio() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosPago tarjeta2 = copyTarjeta(tarjeta1);
		tarjeta2.setCvc(" ");
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta2);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.36:
	 * El cvc de la tarjeta de pago no sigue el formato correcto
	 */
	@Test
	public void testU2_36_reservaTarjetaCVCNoValido() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosPago tarjeta2 = copyTarjeta(tarjeta1);
		tarjeta2.setCvc("1-2-3");
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta2);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.37:
	 * El mes de caducidad de la tarjeta de pago no sigue el formato correcto
	 * Tecnica AVL: Primer valor no valido del rango inferior
	 */
	@Test
	public void testU2_37_reservaTarjetaMesCaducidadNoValido1() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosPago tarjeta2 = copyTarjeta(tarjeta1);
		tarjeta2.setMesCaducidad(0);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta2);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.38:
	 * El mes de caducidad de la tarjeta de pago no sigue el formato correcto
	 * Tecnica AVL: Primer valor no valido del rango superior
	 */
	@Test
	public void testU2_38_reservaTarjetaMesCaducidadNoValido2() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosPago tarjeta2 = copyTarjeta(tarjeta1);
		tarjeta2.setMesCaducidad(13);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta2);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.39:
	 * El año de caducidad de la tarjeta de pago no sigue el formato correcto
	 * Tecnica AVL: Primer valor no valido del rango inferior
	 */
	@Test
	public void testU2_39_reservaTarjetaAnhoCaducidadNoValido1() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosPago tarjeta2 = copyTarjeta(tarjeta1);
		tarjeta2.setAnhoCaducidad(1999);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta2);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.40:
	 * El año de caducidad de la tarjeta de pago no sigue el formato correcto
	 * Tecnica AVL: Primer valor no valido del rango superior
	 */
	@Test
	public void testU2_40_reservaTarjetaAnhoCaducidadNoValido2() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosPago tarjeta2 = copyTarjeta(tarjeta1);
		tarjeta2.setAnhoCaducidad(10000);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta2);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.41:
	 * El proveedor de la tarjeta de pago es nulo
	 */
	@Test
	public void testU2_41_reservaTarjetaProveedorNulo() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosPago tarjeta2 = copyTarjeta(tarjeta1);
		tarjeta2.setProveedor(null);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta2);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.42:
	 * El tipo de la tarjeta de pago es nulo
	 */
	@Test
	public void testU2_42_reservaTarjetaTipoNulo() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		DatosPago tarjeta2 = copyTarjeta(tarjeta1);
		tarjeta2.setTipo(null);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta2);
		
		assertThrows(InvalidDataException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verifyNoInteractions(mockHotelesDAO);
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Test U2.43:
	 * BBDD no accesible
	 */
	@Test
	public void testU2_43_falloBaseDatos() {
		Reserva reservaCompleta1 = copyReserva(reserva1);
		reservaCompleta1.setDatosCliente(cliente1);
		reservaCompleta1.setDatosPago(tarjeta1);
		
		List<Reserva> reservasHotel = new ArrayList<Reserva>();
		reservasHotel.add(reserva1);
		List<Habitacion> habitacionesHotel = new ArrayList<Habitacion>();
		habitacionesHotel.add(habitacion1);
		habitacionesHotel.add(habitacion2);
		Hotel hotelCompleto1 = copyHotel(hotel1);
		hotelCompleto1.setReservas(reservasHotel);
		hotelCompleto1.setHabitaciones(habitacionesHotel);
		
		doThrow(new DataAccessException()).when(mockHotelesDAO).hotel(anyInt());
		assertThrows(DataAccessException.class, () -> sut.confirmarReserva(reservaCompleta1, hotel1));
		
		verify(mockHotelesDAO, times(1)).hotel(hotel1.getIdHotel());
		verify(mockHotelesDAO, never()).crearHotel(any());
		verify(mockHotelesDAO, never()).modificarHotel(any());
		verify(mockHotelesDAO, never()).eliminarHotel(any());
		verifyNoInteractions(mockReservasDAO);
	}
	
	/**
	 * Metodo auxiliar para hacer una copia en memoria de un objeto de hotel
	 * @param hotel el objeto de hotel que se desea clonar
	 * @return el objeto de hotel clonado
	 */
	private Hotel copyHotel(Hotel hotel) {
		Hotel hotelCopy = new Hotel();
		hotelCopy.setIdHotel(hotel.getIdHotel());
		hotelCopy.setNombre(hotel.getNombre());
		hotelCopy.setDireccion(hotel.getDireccion());
		hotelCopy.setLocalidad(hotel.getLocalidad());
		hotelCopy.setCategoria(hotel.getCategoria());
		
		if (hotel.getReservas() == null) {
			hotelCopy.setReservas(null);
		} else {
			hotelCopy.setReservas(new ArrayList<>(hotel.getReservas()));
		}
		
		if (hotel.getHabitaciones() == null) {
			hotelCopy.setHabitaciones(null);
		} else {
			hotelCopy.setHabitaciones(new ArrayList<>(hotel.getHabitaciones()));
		}
		
		return hotelCopy;
	}
	
	/**
	 * Metodo auxiliar para hacer una copia en memoria de un objeto de reserva
	 * @param reserva el objeto de reserva que se desea clonar
	 * @return el objeto de reserva clonado
	 */
	private Reserva copyReserva(Reserva reserva) {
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
	
	/**
	 * Metodo auxiliar para hacer una copia en memoria de un objeto de datos cliente
	 * @param cliente el objeto de datos cliente que se desea clonar
	 * @return el objeto de datos cliente clonado
	 */
	private DatosCliente copyCliente(DatosCliente cliente) {
		DatosCliente clienteCopy = new DatosCliente();
		clienteCopy.setDni(cliente.getDni());
		clienteCopy.setNombre(cliente.getNombre());
		clienteCopy.setPrimerApellido(cliente.getPrimerApellido());
		clienteCopy.setSegundoApellido(cliente.getSegundoApellido());
		clienteCopy.setEmail(cliente.getEmail());
		return clienteCopy;
	}
	
	/**
	 * Metodo auxiliar para hacer una copia en memoria de un objeto de datos pago
	 * @param tarjeta el objeto de datos pago que se desea clonar
	 * @return el objeto de datos pago clonado
	 */
	private DatosPago copyTarjeta(DatosPago tarjeta) {
		DatosPago tarjetaCopy = new DatosPago();
		tarjetaCopy.setNumTarjeta(tarjeta.getNumTarjeta());
		tarjetaCopy.setCvc(tarjeta.getCvc());
		tarjetaCopy.setMesCaducidad(tarjeta.getMesCaducidad());
		tarjetaCopy.setAnhoCaducidad(tarjeta.getAnhoCaducidad());
		tarjetaCopy.setTipo(tarjeta.getTipo());
		tarjetaCopy.setProveedor(tarjeta.getProveedor());
		return tarjetaCopy;
	}
}
