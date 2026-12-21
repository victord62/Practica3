package uchoteles.web;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.Setter;
import uchoteles.common.domain.DatosCliente;
import uchoteles.common.domain.DatosPago;
import uchoteles.common.domain.Habitacion;
import uchoteles.common.domain.Hotel;
import uchoteles.common.domain.ProveedorTarjeta;
import uchoteles.common.domain.Reserva;
import uchoteles.common.domain.ReservaHabitacion;
import uchoteles.common.domain.TipoTarjeta;
import uchoteles.common.interfaces.IGestionReservasUsuario;

@Named
@SessionScoped
@Getter @Setter
public class ReservaBean implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	@EJB
	private IGestionReservasUsuario reservasNegocio;
	
	private LocalDate fechaEntradaIn;
	private LocalDate fechaSalidaIn;
	private Hotel hotelIn;
	private Habitacion habitacionIn;
	
	private LocalDate fechaEntrada;
	private LocalDate fechaSalida;
	private Hotel hotel;
	private Habitacion habitacion;
	private String dni;
	private String nombre;
	private String primerApellido;
	private String segundoApellido;
	private String email;
	private String numTarjeta;
	private String cvc;
	private Integer mesCaducidad;
	private Integer anhoCaducidad;
	private TipoTarjeta tipo;
	private ProveedorTarjeta proveedor;
	private Reserva reserva;
	private int idReserva;
	private boolean pendiente;
	
	public String realizarReserva() {
		if (pendiente == true) {
			return "reservaPendiente.xhtml";
		} else {
			fechaEntrada = fechaEntradaIn;
			fechaSalida = fechaSalidaIn;
			hotel = hotelIn;
			habitacion = habitacionIn;
		}
		
		if (habitacion.getExistentes() == 0) {
			String mensaje = "No hay disponibilidad suficiente para la habitacion seleccionada.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
		}
		
		ReservaHabitacion reservaHabitacion = new ReservaHabitacion();
		reservaHabitacion.setNumHabitaciones(1);
		reservaHabitacion.setPrecioPorHabitacion(habitacion.getPrecioPorNoche());
		reservaHabitacion.setHabitacion(habitacion);
		
		List<ReservaHabitacion> reservaHabitaciones = new ArrayList<ReservaHabitacion>();
		reservaHabitaciones.add(reservaHabitacion);
		
		try {
			reserva = reservasNegocio.crearReserva(fechaEntrada, fechaSalida, reservaHabitaciones, hotel);
			idReserva = reserva.getIdReserva();
			
		} catch (Exception e) {
			String mensaje = "Sucedió un error inesperado al intentar registrar la reserva.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
		}
		
		pendiente = true;
		return "reservaDatos.xhtml";
	}
	
	public String confirmarReserva() {
		LocalDateTime fechaActual = LocalDateTime.now();
		int mesActual = fechaActual.getMonthValue();
		int anhoActual = fechaActual.getYear();
		boolean tarjetaValida = true;
		
		if (anhoCaducidad <= anhoActual) {
			if (anhoCaducidad == anhoActual) {
				if (mesCaducidad < mesActual) {
					tarjetaValida = false;
				}
			} else {
				tarjetaValida = false;
			}
		}
		
		if (tarjetaValida == false) {
			String mensaje = "La tarjeta de pago indicada ya no es válida.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
		}
		
		if (Duration.between(reserva.getFechaRealizacion(), fechaActual).compareTo(Duration.ofSeconds(600)) > 0) {
			String mensaje = "El plazo para confirmar la reserva ha sido excedido.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			pendiente = false;
			return "error.xhtml";
		}
		
		DatosCliente datosCliente = new DatosCliente();
		datosCliente.setDni(dni);
		datosCliente.setNombre(nombre);
		datosCliente.setPrimerApellido(primerApellido);
		datosCliente.setSegundoApellido(segundoApellido);
		datosCliente.setEmail(email);
		
		DatosPago datosPago = new DatosPago();
		datosPago.setNumTarjeta(numTarjeta);
		datosPago.setCvc(cvc);
		datosPago.setMesCaducidad(mesCaducidad);
		datosPago.setAnhoCaducidad(anhoCaducidad);
		datosPago.setTipo(tipo);
		datosPago.setProveedor(proveedor);
		
		reserva.setDatosCliente(datosCliente);
		reserva.setDatosPago(datosPago);
		
		try {
			reserva = reservasNegocio.confirmarReserva(reserva, hotel);
			idReserva = reserva.getIdReserva();
			
		} catch (Exception e) {
			String mensaje = "Sucedió un error inesperado al intentar realizar la confirmación.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			pendiente = false;
			return "error.xhtml";
		}
		
		pendiente = false;
		return "reservaConfirmacion.xhtml";
	}
	
	public TipoTarjeta[] getTipoEnum() {
		return TipoTarjeta.values();
	}
	
	public ProveedorTarjeta[] getProveedorEnum() {
		return ProveedorTarjeta.values();
	}
	
	public int getAnhoActual() {
		return java.time.Year.now().getValue();
	}
}
