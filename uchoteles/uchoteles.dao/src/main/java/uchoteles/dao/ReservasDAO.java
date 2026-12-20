package uchoteles.dao;

import java.util.ArrayList;
import java.util.List;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import jakarta.validation.ConstraintViolationException;
import uchoteles.common.domain.Reserva;
import uchoteles.common.interfaces.IReservasDAO;

@Stateless
public class ReservasDAO implements IReservasDAO {
	
	@PersistenceContext(unitName="uchotelesPU")
	private EntityManager em;
	
	public ReservasDAO() {}
	
	public ReservasDAO(EntityManager em) {
		super();
		this.em = em;
	}
	
	@Override
	public List<Reserva> reservas() {
		String jpql = "SELECT r FROM Reserva r";
		return em.createQuery(jpql, Reserva.class)
				.getResultList();
	}
	
	@Override
	public Reserva reserva(int idReserva) {
		return em.find(Reserva.class, idReserva);
	}
	
	@Override
	public Reserva crearReserva(Reserva r) {
		System.out.println("ReservasDAO-LOG ID: " + r.getIdReserva());
		System.out.println("ReservasDAO-LOG S1");
		
		try {
			System.out.println("ReservasDAO-LOG S2");
			em.persist(r);
			System.out.println("ReservasDAO-LOG S3");
			//em.flush();
			System.out.println("ReservasDAO-LOG S4");
			
		} catch (PersistenceException e) {
			System.out.println("DAO PersistenceException");
			
		} catch (NullPointerException e) {
			System.out.println("DAO NullPointerException");
			
		} catch (IllegalArgumentException e) {
			System.out.println("DAO IllegalArgumentException");
			
		} catch (ConstraintViolationException e) {
			System.out.println("DAO ConstraintViolationException");
			
		} catch (RuntimeException e) {
			System.out.println("DAO UnknownException");
			e.printStackTrace();
			
		} catch (Exception e) {
			System.out.println("DAO AnyException");
			e.printStackTrace();
		}
		
		System.out.println("ReservasDAO-LOG S5");
		System.out.println("ReservasDAO-LOG ID: " + r.getIdReserva());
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
	public List<Reserva> reservasPorHotel(int idHotel) {
		List<Reserva> reservasActuales;
		
		try {
			String jpql = "SELECT r FROM Reserva r WHERE r.HOTEL_FK = :idHotel";
			reservasActuales = em.createQuery(jpql, Reserva.class)
					.setParameter("idHotel", idHotel)
					.getResultList();
		} catch (NoResultException e) { 
			reservasActuales = new ArrayList<Reserva>();
		}
		
		return reservasActuales;
	}
}
