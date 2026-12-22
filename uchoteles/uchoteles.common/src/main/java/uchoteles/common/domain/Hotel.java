package uchoteles.common.domain;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.TableGenerator;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
@Entity(name = "HOTELES")
public class Hotel {
	
	@Id
	@Column(name = "IDHOTEL_PK")
	@GeneratedValue(strategy = GenerationType.TABLE, generator = "HOTELES")
	@TableGenerator(name = "HOTELES", allocationSize = 1)
	private int idHotel;
	
	@Column(nullable = false, length = 255, unique = true)
	private String nombre;
	
	@Column(nullable = false, length = 255)
	private String direccion;
	
	@Column(nullable = false, length = 255)
	private String localidad;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Categoria categoria;
	
	@OneToMany(cascade = CascadeType.PERSIST)
	@JoinColumn(name = "HOTEL_FK")
	private List<Reserva> reservas;
	
	@OneToMany(cascade = CascadeType.PERSIST)
	@JoinColumn(name = "HOTEL_FK")
	private List<Habitacion> habitaciones;
}
