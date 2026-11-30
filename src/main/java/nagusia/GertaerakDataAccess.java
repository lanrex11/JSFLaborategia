package nagusia;

import eredua.JPAUtil;
import eredua.domeinua.Erabiltzailea;
import eredua.domeinua.LoginGertaera;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;

import java.util.*;

import org.hibernate.PropertyValueException;
import org.hibernate.Session;
import org.hibernate.exception.ConstraintViolationException;

public class GertaerakDataAccess {
	public GertaerakDataAccess() {
	}

	public Erabiltzailea createAndStoreErabiltzailea(String izena, String pasahitza, String mota) {
		EntityManager em = JPAUtil.getEntityManager();
		Erabiltzailea e = new Erabiltzailea();
		try {
			em.getTransaction().begin();
			e.setIzena(izena);
			e.setPasahitza(pasahitza);
			e.setMota(mota);
			em.persist(e);
			em.getTransaction().commit();
		} catch (Exception ex) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw ex;
		} finally {
			em.close();
		}
		return e;
	}

	public LoginGertaera createAndStoreLoginGertaera(String erabiltzailea, boolean login, Date data) {
		EntityManager em = JPAUtil.getEntityManager();
		LoginGertaera e = new LoginGertaera();
		try {
			em.getTransaction().begin();
			e.setErabiltzailea((Erabiltzailea) em.find(Erabiltzailea.class, erabiltzailea));
			e.setLogin(login);
			// if (data!=null)
			e.setData(data);
			// else throw new Exception("data falta da");
			em.persist(e);
			em.getTransaction().commit();
		} catch (PersistenceException ex) {
			e = null;
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			if (ex.getCause() instanceof ConstraintViolationException
					|| ex.getCause() instanceof PropertyValueException) {
				System.out.println("Errorea: data falta da");
			}
		} catch (Exception ex) {
			System.out.println("Errorea: erabiltzailea ez da existitzen: " + ex.toString());
			e = null;
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
		} finally {
			em.close();
		}
		return e;
	}

	public Erabiltzailea createAndStoreErabiltzaileaLoginGertaeraBatekin(String izena, String pasahitza, String mota,
			boolean login, Date data) {
		EntityManager em = JPAUtil.getEntityManager();
		Erabiltzailea e = new Erabiltzailea();
		LoginGertaera lg = new LoginGertaera();
		Set<LoginGertaera> gertaerak = new HashSet<LoginGertaera>();
		try {
			em.getTransaction().begin();
			e.setIzena(izena);
			e.setPasahitza(pasahitza);
			e.setMota(mota);
			lg.setErabiltzailea(e);
			lg.setLogin(login);
			lg.setData(data);

			// lg-k e ezagutzen du, baina e-k ez du lg ezagutzen: persistentzia gaizki !!!
			// HashSet<LoginGertaera> gs = new HashSet<LoginGertaera>();
			// gs.add(lg);
			// e.setGertaerak(gs); // Memoria nagusian e-ri lg esleitzen zaio
			// em.persist(e);
			em.persist(lg);
			em.getTransaction().commit();
		} catch (Exception ex) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
				System.out.println("Errorea: " + ex.toString());
			}
		} finally {
			if (em.isOpen()) {
				em.close();
			}
		}
		return e;
	}

	public List<LoginGertaera> getLoginGertaerak() {
		EntityManager em = JPAUtil.getEntityManager();
		List<LoginGertaera> result = new ArrayList<LoginGertaera>();
		try {
			em.getTransaction().begin();
			result = em.createQuery("from LoginGertaera", LoginGertaera.class).getResultList();
			em.getTransaction().commit();
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
		return result;
	}

	public List<Erabiltzailea> getErabiltzaileak() {
		EntityManager em = JPAUtil.getEntityManager();
		List<Erabiltzailea> result = new ArrayList<Erabiltzailea>();
		try {
			em.getTransaction().begin();
			result = em.createQuery("from Erabiltzailea", Erabiltzailea.class).getResultList();
			em.getTransaction().commit();
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
		return result;
	}

	public List<LoginGertaera> getLoginGertaerakv1(String erabiltzaileaIzena) {
		EntityManager em = JPAUtil.getEntityManager();
		List<LoginGertaera> result = new ArrayList<LoginGertaera>();
		try {
			em.getTransaction().begin();
			TypedQuery<LoginGertaera> q = em.createQuery(
					"select lg from LoginGertaera lg inner join lg.erabiltzailea e where e.izena= :erabiltzaileaIzena",
					LoginGertaera.class);
			q.setParameter("erabiltzaileaIzena", erabiltzaileaIzena);
			result = q.getResultList();
			em.getTransaction().commit();
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
		return result;
	}

	public List<LoginGertaera> getLoginGertaerakv2(String erabiltzaileaIzena) {
		EntityManager em = JPAUtil.getEntityManager();
		List<LoginGertaera> result = new ArrayList<LoginGertaera>();
		try {
			em.getTransaction().begin();
			TypedQuery<LoginGertaera> q = em.createQuery(
					"select lg from LoginGertaera lg where lg.erabiltzailea.izena=:erabiltzaileaIzena",
					LoginGertaera.class);
			q.setParameter("erabiltzaileaIzena", erabiltzaileaIzena);
			result = q.getResultList();
			em.getTransaction().commit();
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
		return result;
	}

	public List<LoginGertaera> getLoginGertaerakv3(String erabiltzaileaIzena) {
		EntityManager em = JPAUtil.getEntityManager();
		List<LoginGertaera> result = new ArrayList<LoginGertaera>();
		try {
			em.getTransaction().begin();
			CriteriaBuilder cb = em.getCriteriaBuilder();
			CriteriaQuery<LoginGertaera> query = cb.createQuery(LoginGertaera.class);
			Root<LoginGertaera> loginGertaera = query.from(LoginGertaera.class);
			Join<LoginGertaera, Erabiltzailea> erabiltzailea = loginGertaera.join("erabiltzailea");
			query.select(loginGertaera).where(cb.equal(erabiltzailea.get("izena"), erabiltzaileaIzena));
			result = em.createQuery(query).getResultList();
			em.getTransaction().commit();
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			if (em.isOpen()) {
				em.close();
			}
		}
		return result;
	}

	public boolean deleteErabiltzailea(String erabiltzailea) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Erabiltzailea e = (Erabiltzailea) em.find(Erabiltzailea.class, erabiltzailea);
			// Bere LoginGertaerak ezabatu --> ezabatu bezala agertu baina ez da kentzen
			// print-ean
			// Query q = em.createQuery("delete from LoginGertaera where erabiltzailea =
			// :erab");
			// q.setParameter("erab", e);
			// System.out.println(q.executeUpdate());

			em.remove(e);
			em.getTransaction().commit();
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
				System.out.println("Errorea: " + e.toString());
				return false;
			}
		} finally {
			if (em.isOpen()) {
				em.close();
			}
		}
		return true;
	}

	public Erabiltzailea getErabiltzailea(String erabiltzaileaIzena) {
		EntityManager em = JPAUtil.getEntityManager();
		Erabiltzailea result = null;
		try {
			em.getTransaction().begin();
			TypedQuery<Erabiltzailea> q = em.createQuery(
					"select e from Erabiltzailea e where e.izena= :erabiltzaileaIzena", Erabiltzailea.class);
			q.setParameter("erabiltzaileaIzena", erabiltzaileaIzena);
			result = q.getSingleResult();
			em.getTransaction().commit();
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			System.out.println("Errorea erabiltzailea errekuperatzean: " + e.getMessage());
		} finally {
			em.close();
		}
		return result;
	}

	public static void main(String[] args) {
		GertaerakDataAccess e = new GertaerakDataAccess();
		System.out.println("Gertaeren sorkuntza:"); //
		e.createAndStoreErabiltzailea("Ane", "125", "ikaslea");
		e.createAndStoreLoginGertaera("Ane", true, new Date());
		e.createAndStoreLoginGertaera("Ane", false, new Date());
		e.createAndStoreErabiltzailea("Kepa", "126", "ikaslea");
		e.createAndStoreLoginGertaera("Kepa", true, new Date());
		e.createAndStoreLoginGertaera("Kepa", false, new Date());
		List<Erabiltzailea> er = e.getErabiltzaileak();
		System.out.println("3.1 => Erabiltzaileak:" + er);
		List<LoginGertaera> lg = e.getLoginGertaerak();
		System.out.println("3.1 => Login Gertaerak: " + lg);

		Erabiltzailea erab = lg.get(0).getErabiltzailea();
		// lg.get(0) login gertaeratik erabiltzailea lortzen da: .getErabiltzailea()
		System.out.println("3.2 => " + erab);

		List<LoginGertaera> lg1 = e.getLoginGertaerakv1(erab.getIzena());
		System.out.println("3.3.1 => " + erab.getIzena() + "ren Login Gertaerak: " + lg1);
		List<LoginGertaera> lg2 = e.getLoginGertaerakv2(erab.getIzena());
		System.out.println("3.3.2 => " + erab.getIzena() + "ren Login Gertaerak: " + lg2);
		List<LoginGertaera> lg3 = e.getLoginGertaerakv3(erab.getIzena());
		System.out.println("3.3.3 => " + erab.getIzena() + "ren Login Gertaerak: " + lg3);

		System.out.println("3.4 => " + erab.getGertaerak());

		LoginGertaera lgAne = e.createAndStoreLoginGertaera("Ane", true, null);
		System.out.println("4.1 => " + lgAne);

		e.createAndStoreErabiltzailea("Nekane", "127", "ikaslea");
		e.createAndStoreLoginGertaera("Nekane", true, new Date());
		System.out.println("4.2.1 => " + e.getLoginGertaerak());
		boolean res = e.deleteErabiltzailea("Nekane");
		System.out.println(res);
		System.out.println("4.2.2 => " + e.getLoginGertaerak());

		erab = e.createAndStoreErabiltzaileaLoginGertaeraBatekin("Peru", "128", "ikaslea", true, new Date());
		System.out.println("4.3.1 => " + e.getErabiltzaileak());
		System.out.println("4.3.2 => Erabiltzailea: " + erab + " Bere gertaerak: " + erab.getGertaerak());
		System.out.println("4.3.3 => " + e.getLoginGertaerak());

		System.out.println("4.4 => Erabiltzailea: " + erab); // Peru izango da
		System.out.println("4.4.1 => " + erab.getGertaerak()); // erab objektuak ez du login gertaerarik
		erab = e.getErabiltzailea("Peru");
		System.out.println("4.4.2 => " + erab.getGertaerak()); // Orain bai: datu-basetik ekarri da eta!!
	}

	/*
	 * Trantsakzio kanpoan: System.out.println("3.1 => Login Gertaerak: "+lg); -->
	 * Erabiltzailea eskuratzekoan, errorea altxa LAZYn Dena den, erabiltzaileen
	 * datuak atzitzen badira transakzioaren barruan: System.out.println
	 * ("get... "+result) instrukzioak behar ditu gertaeren datuak eta dagozkien
	 * erabiltzaileen datuak Orduan gertaeren datuak ondo erakusten dira (baita
	 * transakziotik kanpo ere, erabiltzaileen datuak jadanik kargatu direlak:
	 * System.out.println("3.1 => Erabiltzaileak:" + er); ondo egin du
	 */
}