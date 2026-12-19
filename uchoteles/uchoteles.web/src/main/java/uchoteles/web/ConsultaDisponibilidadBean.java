package uchoteles.web;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.Setter;
import uchoteles.common.domain.Habitacion;
import uchoteles.common.domain.Hotel;
import uchoteles.common.interfaces.IGestionReservasUsuario;

@Named
@RequestScoped
@Getter @Setter
public class ConsultaDisponibilidadBean implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	@EJB
	private IGestionReservasUsuario reservasNegocio;
	
	private LocalDate fechaEntrada;
	private LocalDate fechaSalida;
	private Hotel hotel;
	private List<Habitacion> habitaciones;
	
	public String consultar() {
		if ((fechaEntrada == null) || (fechaSalida == null) || (hotel == null)) {
			String mensaje = "Alguno de los valores de entrada no son válidos.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
		}
		
		if (fechaEntrada.isAfter(fechaSalida) || fechaEntrada.isEqual(fechaSalida)) {
			String mensaje = "La fecha de entrada es igual o posterior a la fecha de salida.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
		}
		
		try {
			habitaciones = reservasNegocio.consultarDisponibilidadHabitaciones(fechaEntrada, fechaSalida, hotel);
		} catch (Exception e) {
			String mensaje = "Sucedió un error inesperado al intentar realizar la consulta.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
		}
		
		return "hotelesDisponibilidad.xhtml";
	}
}
