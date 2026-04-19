package backendturnos.repository;

import backendturnos.models.Servicio;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class ServicioRepository {

    @PersistenceContext
    private EntityManager em;

    public Servicio create(Servicio s) {
        em.persist(s);
        return s;
    }

    public Servicio update(Servicio s) {
        return em.merge(s);
    }

    public void delete(Integer id) {
        Servicio s = em.find(Servicio.class, id);
        if (s != null) em.remove(s);
    }

    public Servicio find(Integer id) { return em.find(Servicio.class, id); }

    public List<Servicio> findAll() {
        return em.createQuery("SELECT s FROM Servicio s", Servicio.class).getResultList();
    }
}

