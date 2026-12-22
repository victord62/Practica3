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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
@Entity
public class Reserva {
	
	@Id
	@GeneratedValue(strategy = GenerationType.TABLE, generator = "RESERVA")
	private int idReserva;
	
	@Column(nullable = false)
	private LocalDateTime fechaRealizacion;
	
	@Column(nullable = false)
	private LocalDate fechaEntrada;
	
	@Column(nullable = false)
	private LocalDate fechaSalida;
	
	@ManyToOne(cascade = CascadeType.PERSIST)
	private DatosCliente datosCliente;
	
	@ManyToOne(cascade = CascadeType.PERSIST)
	private DatosPago datosPago;
	
	@OneToMany(cascade = CascadeType.PERSIST)
	@NotEmpty
	private List<ReservaHabitacion> reservasHabitacion;
	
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
