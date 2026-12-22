package uchoteles.dao;

import java.util.ArrayList;
import java.util.List;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import uchoteles.common.domain.Hotel;
import uchoteles.common.domain.Reserva;
import uchoteles.common.interfaces.IReservasDAO;

@Stateless
public class ReservasDAO implements IReservasDAO {
	
	@PersistenceContext(unitName="uchotelesPU")
	private EntityManager em;
	
	@Override
	public List<Reserva> reservas() {
		String jpql = "SELECT r FROM RESERVAS r";
		return em.createQuery(jpql, Reserva.class)
				.getResultList();
	}
	
	@Override
	public Reserva reserva(int idReserva) {
		return em.find(Reserva.class, idReserva);
	}
	
	@Override
	public Reserva crearReserva(Reserva r) {
		em.persist(r);
		return r;
	}
	
	@Override
	public Reserva modificarReserva(Reserva r) {
		Reserva reservaActual = em.find(Reserva.class, r.getIdReserva());
		
		if (reservaActual == null) {
			throw new EntityNotFoundException();
		} else {
			reservaActual.setFechaRealizacion(r.getFechaRealizacion());
			reservaActual.setFechaEntrada(r.getFechaEntrada());
			reservaActual.setFechaSalida(r.getFechaSalida());
			reservaActual.setDatosCliente(r.getDatosCliente());
			reservaActual.setDatosPago(r.getDatosPago());
			reservaActual.setReservasHabitacion(r.getReservasHabitacion());
		}
		
		em.merge(reservaActual);
		return reservaActual;
	}
	
	@Override
	public Reserva eliminarReserva(Reserva r) {
		Reserva reservaActual = em.find(Reserva.class, r.getIdReserva());
		
		if (reservaActual == null) {
			throw new EntityNotFoundException();
		} else {
			em.remove(reservaActual);
		}
		
		return reservaActual;
	}
	
	@Override
	public List<Reserva> reservasPorHotel(Hotel hotel) {
		List<Reserva> reservasActuales;
		
		try {
			String jpql = "SELECT r FROM RESERVAS r WHERE r.hotel = :hotel";
			reservasActuales = em.createQuery(jpql, Reserva.class)
					.setParameter("hotel", hotel)
					.getResultList();
		} catch (NoResultException e) {
			reservasActuales = new ArrayList<Reserva>();
		}
		
		return reservasActuales;
	}
}
