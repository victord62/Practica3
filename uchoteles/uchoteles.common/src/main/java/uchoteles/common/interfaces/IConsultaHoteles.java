package uchoteles.common.interfaces;

import java.util.List;

import jakarta.ejb.Local;
import uchoteles.common.domain.*;

@Local
public interface IConsultaHoteles {
	
	public Hotel buscarHotelNombre(String nombre);
	
	public List<Hotel> buscarHotelLocalidad(String localidad);
}
