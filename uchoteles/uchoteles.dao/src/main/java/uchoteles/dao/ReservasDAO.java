package uchoteles.dao;

import java.util.List;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import uchoteles.common.domain.Reserva;
import uchoteles.common.interfaces.IReservasDAO;

@Stateless
public class ReservasDAO implements IReservasDAO {
	
	@PersistenceContext(unitName="uchotelesPU")
	private EntityManager em;
	
	@Override
	public List<Reserva> reservas() {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public Reserva reserva(int idReserva) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public Reserva crearReserva(Reserva r) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public Reserva modificarReserva(Reserva r) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public Reserva eliminarReserva(Reserva r) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public List<Reserva> reservasPorHotel(int idHotel) {
		// TODO Auto-generated method stub
		return null;
	}
}
