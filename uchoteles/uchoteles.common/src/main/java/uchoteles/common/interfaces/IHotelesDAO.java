package uchoteles.common.interfaces;

import java.util.List;

import jakarta.ejb.Local;
import uchoteles.common.domain.*;

@Local
public interface IHotelesDAO {
	
	public List<Hotel> hoteles();
	
	public Hotel hotel(int idHotel);
	
	public Hotel crearHotel(Hotel h);
	
	public Hotel modificarHotel(Hotel h);
	
	public Hotel eliminarHotel(Hotel h);
	
	public Hotel hotelPorNombre(String nombre);
	
	public List<Hotel> hotelesPorLocalidad(String localidad);
}
