package uchoteles.web;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.Setter;
import uchoteles.common.domain.Reserva;
import uchoteles.common.interfaces.IGestionReservasUsuario;

@Named
@RequestScoped
@Getter @Setter
public class ConsultaReservaBean {
	
	@EJB
	private IGestionReservasUsuario reservasNegocio;
	
	private Integer id;
	private String dni;
	private Reserva reserva;
	private String apellidos;
	
	public String consultar() {
		if (id < 0) {
			String mensaje = "El identificador de la reserva introducido está fuera del rango válido.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
		}
		
		try {
			reserva = reservasNegocio.consultarReserva(id, dni);
			
		} catch (Exception e) {
			String mensaje = "Sucedió un error inesperado al intentar realizar la consulta.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
		}
		
		if (reserva == null) {
			String mensaje = "La reserva indicada no existe.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
		}
		
		if (reserva.getDatosCliente() == null || reserva.getDatosPago()  == null) {
			String mensaje = "La reserva indicada todavía no es válida, al no haberse confirmado.";
			FacesContext.getCurrentInstance().getExternalContext().getFlash().put("error", mensaje);
			return "error.xhtml";
		}
		
		String apellido1 = reserva.getDatosCliente().getPrimerApellido();
		String apellido2 = reserva.getDatosCliente().getSegundoApellido();
		
		if (apellido2 == null || apellido2.trim().length() == 0) {
			apellidos = apellido1;
		} else {
			apellidos = apellido1 + " " + apellido2;
		}
		
		return "reservaInformacion.xhtml";
	}
}
