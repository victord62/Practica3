package uchoteles.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintViolationException;
import uchoteles.common.domain.DatosCliente;
import uchoteles.common.domain.DatosPago;
import uchoteles.common.domain.Habitacion;
import uchoteles.common.domain.ProveedorTarjeta;
import uchoteles.common.domain.Reserva;
import uchoteles.common.domain.ReservaHabitacion;
import uchoteles.common.domain.TipoHabitacion;
import uchoteles.common.domain.TipoTarjeta;

/**
 * Clase de prueba para el metodo ReservasDAO.crearReserva().
 * Vease el informe del plan de pruebas para mas detalles.
 */
public class CrearReservaDAOTest {
	
	private ReservasDAO sut;
	private EntityManager mockEManager;
	
	private static DatosCliente cliente1;
	private static DatosPago tarjeta1;
	private static Habitacion habitacion1;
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
		tarjeta1.setMesCaducidad(7);
		tarjeta1.setAnhoCaducidad(2030);
		tarjeta1.setTipo(TipoTarjeta.DEBITO);
		tarjeta1.setProveedor(ProveedorTarjeta.MASTERCARD);
		
		habitacion1 = new Habitacion();
		habitacion1.setIdHabitacion(1);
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
	 * Metodo para preparar el sistema bajo prueba y los mocks necesarios
	 */
	@BeforeEach
	public void initTest() {
		sut = new ReservasDAO();
		mockEManager = mock(EntityManager.class);
		
		try {
			Field campoEManager = ReservasDAO.class.getDeclaredField("em");
			campoEManager.setAccessible(true);
			campoEManager.set(sut, mockEManager);
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Test U1.1:
	 * Nueva reserva completa
	 */
	@Test
	public void testU1_01_reservaCompleta() {
		LocalDateTime fechaRealizacion = LocalDateTime.parse("2026-10-27T11:55");
		LocalDate fechaEntrada = LocalDate.parse("2026-11-19");
		LocalDate fechaSalida = LocalDate.parse("2026-11-20");
		
		Reserva reserva = copyReserva(reserva1);
		reserva.setFechaRealizacion(fechaRealizacion);
		reserva.setFechaEntrada(fechaEntrada);
		reserva.setFechaSalida(fechaSalida);
		reserva.setDatosCliente(cliente1);
		reserva.setDatosPago(tarjeta1);
		
		doAnswer(invocation -> {
			Reserva reservaIn = invocation.getArgument(0);
			reservaIn.setIdReserva(1);
			return null;
		}).when(mockEManager).persist(reserva);
		
		assertEquals(sut.crearReserva(reserva).getIdReserva(), 1);
		verify(mockEManager, times(1)).persist(reserva);
	}
	
	/**
	 * Test U1.2:
	 * Nueva reserva incompleta, sin cliente ni tarjeta
	 */
	@Test
	public void testU1_02_reservaIncompleta() {
		LocalDateTime fechaRealizacion = LocalDateTime.parse("2026-10-28T11:55");
		LocalDate fechaEntrada = LocalDate.parse("2026-11-22");
		LocalDate fechaSalida = LocalDate.parse("2026-11-23");
		
		Reserva reserva = copyReserva(reserva1);
		reserva.setFechaRealizacion(fechaRealizacion);
		reserva.setFechaEntrada(fechaEntrada);
		reserva.setFechaSalida(fechaSalida);
		reserva.setDatosCliente(null);
		reserva.setDatosPago(null);
		
		doAnswer(invocation -> {
			Reserva reservaIn = invocation.getArgument(0);
			reservaIn.setIdReserva(2);
			return null;
		}).when(mockEManager).persist(reserva);
		
		assertEquals(sut.crearReserva(reserva).getIdReserva(), 2);
		verify(mockEManager, times(1)).persist(reserva);
	}
	
	/**
	 * Test U1.3:
	 * La lista de habitaciones de la reserva es nula
	 */
	@Test
	public void testU1_03_reservaHabitacionesNulas() {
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
		
		doThrow(new ConstraintViolationException(null)).when(mockEManager).persist(reserva);
		
		assertThrows(ConstraintViolationException.class, () -> sut.crearReserva(reserva));
		verify(mockEManager, times(1)).persist(reserva);
	}
	
	/**
	 * Test U1.4:
	 * La lista de habitaciones de la reserva esta vacia
	 */
	@Test
	public void testU1_04_reservaHabitacionesVacia() {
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
		
		doThrow(new ConstraintViolationException(null)).when(mockEManager).persist(reserva);
		
		assertThrows(ConstraintViolationException.class, () -> sut.crearReserva(reserva));
		verify(mockEManager, times(1)).persist(reserva);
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
