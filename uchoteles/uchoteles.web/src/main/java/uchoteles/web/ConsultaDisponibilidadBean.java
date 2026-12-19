package uchoteles.web;

import java.io.Serializable;
import java.time.LocalDate;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.Setter;
import uchoteles.common.interfaces.IGestionReservasUsuario;

@Named
@RequestScoped
@Getter @Setter
public class ConsultaDisponibilidadBean implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	@EJB
	private IGestionReservasUsuario reservasNegocio;
	
	private String nombre;
	private LocalDate fechaEntrada;
	private LocalDate fechaSalida;
	
	public String consultar() {
		return "hotelesDisponibilidad.xhtml";
	}
}
