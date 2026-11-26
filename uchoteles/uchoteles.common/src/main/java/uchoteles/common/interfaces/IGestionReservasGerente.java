package uchoteles.common.interfaces;

import java.util.List;

import uchoteles.common.domain.*;

public interface IGestionReservasGerente {
	
	public List<Reserva> consultarReservas(Hotel h);
}
