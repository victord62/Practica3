package uchoteles.business;

import java.util.List;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import uchoteles.common.domain.Categoria;
import uchoteles.common.domain.Hotel;
import uchoteles.common.interfaces.IHotelesDAO;

@Singleton
@Startup
public class GestionDatos {
	
	public static final boolean DATOS_EJEMPLO = true;
	
	@EJB
	private IHotelesDAO hotelesDAO;
	
	@PostConstruct
	public void inicializar() {
		if (DATOS_EJEMPLO) {
			inicializarDatos();
		}
	}
	
	public void borrarDatos() {
		List<Hotel> hoteles = hotelesDAO.hoteles();
		for (Hotel hotel : hoteles) {
			hotelesDAO.eliminarHotel(hotel);
		}
	}
	
	private void inicializarDatos() {
		Hotel hotel1 = new Hotel();
		hotel1.setIdHotel(1);
		hotel1.setNombre("Gran Hotel Bali");
		hotel1.setDireccion("Calle Luis Prendes 4");
		hotel1.setLocalidad("Benidorm");
		hotel1.setCategoria(Categoria.STARS_5);
		hotel1.setReservas(null);
		hotel1.setHabitaciones(null);
		hotelesDAO.crearHotel(hotel1);
		
		Hotel hotel2 = new Hotel();
		hotel2.setIdHotel(2);
		hotel2.setNombre("Hotel Gold Arcos");
		hotel2.setDireccion("Calle de Lepanto 24");
		hotel2.setLocalidad("Benidorm");
		hotel2.setCategoria(Categoria.STARS_4);
		hotel2.setReservas(null);
		hotel2.setHabitaciones(null);
		hotelesDAO.crearHotel(hotel2);
		
		Hotel hotel3 = new Hotel();
		hotel3.setIdHotel(3);
		hotel3.setNombre("Villa del Mar Hotel");
		hotel3.setDireccion("Avenida de la Armada Española 1");
		hotel3.setLocalidad("Benidorm");
		hotel3.setCategoria(Categoria.STARS_5);
		hotel3.setReservas(null);
		hotel3.setHabitaciones(null);
		hotelesDAO.crearHotel(hotel3);
		
		Hotel hotel4 = new Hotel();
		hotel4.setIdHotel(4);
		hotel4.setNombre("Hotel Villa Jerez");
		hotel4.setDireccion("Avenida de la Cruz Roja 7");
		hotel4.setLocalidad("Jerez de la Frontera");
		hotel4.setCategoria(Categoria.STARS_5);
		hotel4.setReservas(null);
		hotel4.setHabitaciones(null);
		hotelesDAO.crearHotel(hotel4);
		
		Hotel hotel5 = new Hotel();
		hotel5.setIdHotel(5);
		hotel5.setNombre("Hotel Trafalgar");
		hotel5.setDireccion("Calle Corredera 58");
		hotel5.setLocalidad("Jerez de la Frontera");
		hotel5.setCategoria(Categoria.STARS_3);
		hotel5.setReservas(null);
		hotel5.setHabitaciones(null);
		hotelesDAO.crearHotel(hotel5);
		
		Hotel hotel6 = new Hotel();
		hotel6.setIdHotel(6);
		hotel6.setNombre("Posada de San José");
		hotel6.setDireccion("Ronda Julián Romero 4");
		hotel6.setLocalidad("Cuenca");
		hotel6.setCategoria(Categoria.STARS_4);
		hotel6.setReservas(null);
		hotel6.setHabitaciones(null);
		hotelesDAO.crearHotel(hotel6);
	}
}
