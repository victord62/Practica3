package uchoteles.common.interfaces;

import java.util.List;

import jakarta.ejb.Local;
import uchoteles.common.domain.*;

@Local
public interface IGestionReservasGerente {
	
	public List<Reserva> consultarReservas(Hotel h);
}
