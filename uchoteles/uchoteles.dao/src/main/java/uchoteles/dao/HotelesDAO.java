package uchoteles.dao;

import java.util.List;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import uchoteles.common.domain.Hotel;
import uchoteles.common.interfaces.IHotelesDAO;

@Stateless
public class HotelesDAO implements IHotelesDAO {
	
	@PersistenceContext(unitName="uchotelesPU")
	private EntityManager em;
	
	@Override
	public List<Hotel> hoteles() {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public Hotel hotel(int idHotel) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public Hotel crearHotel(Hotel h) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public Hotel modificarHotel(Hotel h) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public Hotel eliminarHotel(Hotel h) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public Hotel hotelPorNombre(String nombre) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public List<Hotel> hotelesPorLocalidad(String localidad) {
		// TODO Auto-generated method stub
		return null;
	}
}
