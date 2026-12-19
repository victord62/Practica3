package uchoteles.web;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.Setter;
import uchoteles.common.domain.Hotel;
import uchoteles.common.interfaces.IConsultaHoteles;

@Named
@SessionScoped
@Getter @Setter
public class ConsultaHotelesBean implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	@EJB
	private IConsultaHoteles hotelesNegocio;
	
	private String nombre;
	private String localidad;
	private List<Hotel> hoteles;
	
	public String consultarPorNombre() {
		if ((nombre == null) || (nombre.trim().length() == 0)) {
			String mensaje = "El nombre introducido no es una cadena de texto válida.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
		}
		
		Hotel hotelActual = null;
		
		try {
			hotelActual = hotelesNegocio.buscarHotelNombre(nombre);
		} catch (Exception e) {
			String mensaje = "Sucedió un error inesperado al intentar realizar la consulta.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
		}
		
		if (hotelActual == null) {
			String mensaje = "No se pudo encontrar el hotel indicado.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
			
		} else {
			hoteles = new ArrayList<Hotel>();
			hoteles.add(hotelActual);
			return "hotelesConsulta.xhtml";
		}
	}
	
	public String consultarPorLocalidad() {
		if ((localidad == null) || (localidad.trim().length() == 0)) {
			String mensaje = "El nombre introducido no es una cadena de texto válida.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
		}
		
		List<Hotel> hotelesActuales = null;
		
		try {
			hotelesActuales = hotelesNegocio.buscarHotelLocalidad(localidad);
		} catch (Exception e) {
			String mensaje = "Sucedió un error inesperado al intentar realizar la consulta.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
		}
		
		if ((hotelesActuales == null) || (hotelesActuales.size() == 0)) {
			String mensaje = "No se pudieron encontrar hoteles en la localidad indicada.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
			
		} else {
			hoteles = hotelesActuales;
			return "hotelesConsulta.xhtml";
		}
	}
}
