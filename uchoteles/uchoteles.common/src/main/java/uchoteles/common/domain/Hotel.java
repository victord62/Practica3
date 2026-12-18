package uchoteles.common.domain;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
@Entity
public class Hotel {
	
	@Id
	@GeneratedValue
	private int idHotel;
	
	@Column(nullable = false)
	private String nombre;
	
	@Column(nullable = false)
	private String direccion;
	
	@Column(nullable = false)
	private String localidad;
	
	@Enumerated
	@Column(nullable = false)
	private Categoria categoria;
	
	@Transient
	private List<Reserva> reservas;
	
	@Transient
	private List<Habitacion> habitaciones;
}
