package uchoteles.dao;

import java.util.ArrayList;
import java.util.List;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import uchoteles.common.domain.Hotel;
import uchoteles.common.interfaces.IHotelesDAO;

@Stateless
public class HotelesDAO implements IHotelesDAO {
	
	@PersistenceContext(unitName="uchotelesPU")
	private EntityManager em;
	
	@Override
	public List<Hotel> hoteles() {
		String jpql = "SELECT h FROM HOTELES h";
		return em.createQuery(jpql, Hotel.class)
				.getResultList();
	}
	
	@Override
	public Hotel hotel(int idHotel) {
		return em.find(Hotel.class, idHotel);
	}
	
	@Override
	public Hotel crearHotel(Hotel h) {
		em.persist(h);
		return h;
	}
	
	@Override
	public Hotel modificarHotel(Hotel h) {
		Hotel hotelActual = em.find(Hotel.class, h.getIdHotel());
		
		if (hotelActual == null) {
			throw new EntityNotFoundException();
		} else {
			hotelActual.setNombre(h.getNombre());
			hotelActual.setDireccion(h.getDireccion());
			hotelActual.setLocalidad(h.getLocalidad());
			hotelActual.setCategoria(h.getCategoria());
			hotelActual.setReservas(h.getReservas());
			hotelActual.setHabitaciones(h.getHabitaciones());
		}
		
		em.merge(hotelActual);
		return hotelActual;
	}
	
	@Override
	public Hotel eliminarHotel(Hotel h) {
		Hotel hotelActual = em.find(Hotel.class, h.getIdHotel());
		
		if (hotelActual == null) {
			throw new EntityNotFoundException();
		} else {
			em.remove(hotelActual);
		}
		
		return hotelActual;
	}
	
	@Override
	public Hotel hotelPorNombre(String nombre) {
		Hotel hotelActual;
		
		try {
			String jpql = "SELECT h FROM HOTELES h WHERE h.nombre = :nombre";
			hotelActual = em.createQuery(jpql, Hotel.class)
					.setParameter("nombre", nombre)
					.getSingleResult();
		} catch (NoResultException e) { 
			hotelActual = null;
		}
		
		return hotelActual;
	}
	
	@Override
	public List<Hotel> hotelesPorLocalidad(String localidad) {
		List<Hotel> hotelesActuales;
		
		try {
			String jpql = "SELECT h FROM HOTELES h WHERE h.localidad = :localidad";
			hotelesActuales = em.createQuery(jpql, Hotel.class)
					.setParameter("localidad", localidad)
					.getResultList();
		} catch (NoResultException e) { 
			hotelesActuales = new ArrayList<Hotel>();
		}
		
		return hotelesActuales;
	}
}
