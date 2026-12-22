package uchoteles.common.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.TableGenerator;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
@Entity(name = "RESERVAS")
public class Reserva {
	
	@Id
	@Column(name = "IDRESERVA_PK")
	@GeneratedValue(strategy = GenerationType.TABLE, generator = "RESERVAS")
	@TableGenerator(name = "RESERVAS", allocationSize = 1)
	private int idReserva;
	
	@Column(nullable = false)
	private LocalDateTime fechaRealizacion;
	
	@Column(nullable = false)
	private LocalDate fechaEntrada;
	
	@Column(nullable = false)
	private LocalDate fechaSalida;
	
	@ManyToOne(cascade = CascadeType.PERSIST)
	@JoinColumn(name = "DATOSCLIENTE_FK")
	private DatosCliente datosCliente;
	
	@ManyToOne(cascade = CascadeType.PERSIST)
	@JoinColumn(name = "DATOSPAGO_FK")
	private DatosPago datosPago;
	
	@OneToMany(cascade = CascadeType.PERSIST)
	@JoinColumn(name = "RESERVA_FK")
	@NotEmpty
	private List<ReservaHabitacion> reservasHabitacion;
	
	@ManyToOne
	@JoinColumn(name = "HOTEL_FK")
	private Hotel hotel;
	
	public double getImporte() {
		double importe = 0.0;
		
		for (ReservaHabitacion reserva : reservasHabitacion) {
			importe = importe + reserva.getPrecioPorHabitacion() * reserva.getNumHabitaciones();
		}
		
		return importe;
	}
	
	public boolean isCompletada() {
		boolean completada = false;
		
		if (datosCliente != null && datosPago != null) {
			completada = true;
		}
		
		return completada;
	}
}
