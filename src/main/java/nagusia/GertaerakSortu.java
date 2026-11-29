package nagusia;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import eredua.JPAUtil;
import eredua.domeinua.Erabiltzailea;
import eredua.domeinua.LoginGertaera;
import java.util.*;

//new egitean: 			--> transient egoera
//persist egitean: 	transient --> managed egoerara
//commit egitean: 	

public class GertaerakSortu {
	public GertaerakSortu() {
	}

	private void createAndStoreLoginGertaera(Long id, String deskribapena, Date data) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			LoginGertaera e = new LoginGertaera();
			e.setId(id);
			e.setDeskribapena(deskribapena);
			e.setData(data);
			em.persist(e);
			em.getTransaction().commit();
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	private void createAndStoreLoginGertaera(String deskribapena, Date data) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			LoginGertaera e = new LoginGertaera();
			e.setDeskribapena(deskribapena);
			e.setData(data);
			em.persist(e);
			em.getTransaction().commit();
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	private List<LoginGertaera> gertaerakZerrendatu() {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			List<LoginGertaera> result = em.createQuery("from LoginGertaera", LoginGertaera.class).getResultList();
			em.getTransaction().commit();
			return result;
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	private void createAndStoreErabiltzailea(String izena, String pasahitza, String mota) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Erabiltzailea u = new Erabiltzailea();
			u.setIzena(izena);
			u.setPasahitza(pasahitza);
			u.setMota(mota);
			em.persist(u);
			em.getTransaction().commit();
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	private void createAndStoreLoginGertaera(String erabil, boolean login, Date data) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			TypedQuery<Erabiltzailea> q = em.createQuery("SELECT e FROM Erabiltzailea e WHERE e.izena = :erabiltzailea",
					Erabiltzailea.class);
			q.setParameter("erabiltzailea", erabil);
			List<Erabiltzailea> result = q.getResultList();
			if (!result.isEmpty()) {
				LoginGertaera e = new LoginGertaera();
				e.setErabiltzailea(result.get(0));
				e.setLogin(login);
				e.setData(data);
				em.persist(e);
				em.getTransaction().commit();
			} else {
				System.out.println("Errorea: erabiltzailea ez da existitzen: " + erabil);
				em.getTransaction().rollback();
			}
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	public static void main(String[] args) {
		GertaerakSortu e = new GertaerakSortu();
		System.out.println("Gertaeren sorkuntza:");
		/*
		 * // e.createAndStoreLoginGertaera(1L,"Anek ondo egin du logina", new Date());
		 * // e.createAndStoreLoginGertaera(2L,"Nerea saiatu da login egiten", new
		 * Date()); // e.createAndStoreLoginGertaera(3L,"Kepak ondo egin du logina", new
		 * Date()); e.createAndStoreLoginGertaera("Anek ondo egin du logina", new
		 * Date()); e.createAndStoreLoginGertaera("Nerea saiatu da login egiten", new
		 * Date()); e.createAndStoreLoginGertaera("Kepak ondo egin du logina", new
		 * Date()); System.out.println("Gertaeren zerrenda:"); List<LoginGertaera>
		 * gertaerak = e.gertaerakZerrendatu(); for (LoginGertaera g : gertaerak) {
		 * System.out.println("Id: " + g.getId() + " Deskribapena: " +
		 * g.getDeskribapena() + " Data: " + g.getData()); }
		 */
		e.createAndStoreErabiltzailea("Ane", "125", "ikaslea");
		e.createAndStoreLoginGertaera("Ane", true, new Date());
		e.createAndStoreLoginGertaera("Ane", false, new Date());
		System.out.println("Gertaeren zerrenda:");
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			List<LoginGertaera> result = em.createQuery("from LoginGertaera", LoginGertaera.class).getResultList();
			for (int i = 0; i < result.size(); i++) {
				LoginGertaera ev = (LoginGertaera) result.get(i);
				System.out.println("Id: " + ev.getId() + " Deskribapena: " + ev.getDeskribapena() + " Data: "
						+ ev.getData() + " Login: " + ev.isLogin());
			}
			em.getTransaction().commit();
		} catch (Exception ex) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw ex;
		} finally {
			em.close();
		}
	}
}