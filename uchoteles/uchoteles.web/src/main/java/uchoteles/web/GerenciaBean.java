package uchoteles.web;

import java.util.List;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.Setter;
import uchoteles.common.domain.Hotel;
import uchoteles.common.domain.Reserva;
import uchoteles.common.interfaces.IConsultaHoteles;
import uchoteles.common.interfaces.IGestionReservasGerente;

@Named
@RequestScoped
@Getter @Setter
public class GerenciaBean {
	
	@EJB
	private IGestionReservasGerente reservasNegocio;
	
	@EJB
	private IConsultaHoteles hotelesNegocio;
	
	private String nombre;
	private Hotel hotel;
	private List<Reserva> reservas;
	
	public String consultarReservas() {
		try {
			hotel = hotelesNegocio.buscarHotelNombre(nombre);
		} catch (Exception e) {
			String mensaje = "No se pudo localizar el hotel indicado.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
		}
		
		try {
			reservas = reservasNegocio.consultarReservas(hotel);
		} catch (Exception e) {
			String mensaje = "Sucedió un error inesperado al intentar realizar la consulta.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
		}
		
		return "gerenciaReservas.xhtml";
	}
}
