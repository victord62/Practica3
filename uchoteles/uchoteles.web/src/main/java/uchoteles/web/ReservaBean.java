package uchoteles.web;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.Setter;
import uchoteles.common.domain.Habitacion;
import uchoteles.common.domain.Hotel;
import uchoteles.common.domain.ReservaHabitacion;
import uchoteles.common.interfaces.IGestionReservasUsuario;

@Named
@SessionScoped
@Getter @Setter
public class ReservaBean implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	@EJB
	private IGestionReservasUsuario reservasNegocio;
	
	private LocalDate fechaEntrada;
	private LocalDate fechaSalida;
	private Hotel hotel;
	private Habitacion habitacion;
	
	public String realizarReserva() {
		ReservaHabitacion reservaHabitacion = new ReservaHabitacion();
		reservaHabitacion.setNumHabitaciones(1);
		reservaHabitacion.setPrecioPorHabitacion(habitacion.getPrecioPorNoche());
		reservaHabitacion.setHabitacion(habitacion);
		
		List<ReservaHabitacion> reservaHabitaciones = new ArrayList<ReservaHabitacion>();
		reservaHabitaciones.add(reservaHabitacion);
		
		try {
			reservasNegocio.crearReserva(fechaEntrada, fechaSalida, reservaHabitaciones, hotel);
		} catch (Exception e) {
			String mensaje = "Sucedió un error inesperado al intentar realizar la consulta.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
		}
		
		return "reservaDatos.xhtml";
	}
}
