package uchoteles.web;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.Setter;
import uchoteles.common.domain.Hotel;
import uchoteles.common.interfaces.IConsultaHoteles;

@Named
@RequestScoped
@Getter @Setter
public class ConsultaHotelesBean {
	
	@EJB
	private IConsultaHoteles negocio;
	
	private String nombre;
	private String localidad;
	private String direccion;
	
	public String consultarPorNombre() {
		if ((nombre == null) || (nombre.trim().length() == 0)) {
			String mensaje = "El nombre introducido no es una cadena de texto válida.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
		}
		
		Hotel hotel = null;
		
		try {
			hotel = negocio.buscarHotelNombre(nombre);
		} catch (Exception e) {
			String mensaje = "Sucedió un error inesperado al intentar realizar la consulta.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
		}
		
		if (hotel == null) {
			String mensaje = "No se pudo encontrar el hotel indicado.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
			
		} else {
			localidad = hotel.getLocalidad();
			direccion = hotel.getDireccion();
			return "hotelesConsulta.xhtml";
		}
	}
}
