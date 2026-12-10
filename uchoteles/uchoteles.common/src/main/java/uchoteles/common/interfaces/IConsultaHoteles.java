package uchoteles.common.interfaces;

import java.util.List;

import uchoteles.common.domain.*;

public interface IConsultaHoteles {
	
	public Hotel buscarHotelNombre(String nombre);
	
	public List<Hotel> buscarHotelLocalidad(String localidad);
}
