package backendturnos.repository;

import backendturnos.models.HorarioDisponibilidad;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class HorarioDisponibilidadRepository {

    @PersistenceContext
    private EntityManager em;

    public HorarioDisponibilidad create(HorarioDisponibilidad h) {
        em.persist(h);
        return h;
    }

    public HorarioDisponibilidad update(HorarioDisponibilidad h) { return em.merge(h); }

    public void delete(Integer id) {
        HorarioDisponibilidad h = em.find(HorarioDisponibilidad.class, id);
        if (h != null) em.remove(h);
    }

    public HorarioDisponibilidad find(Integer id) { return em.find(HorarioDisponibilidad.class, id); }

    public List<HorarioDisponibilidad> findByDisponibilidadId(Integer disponibilidadId) {
        return em.createQuery("SELECT h FROM HorarioDisponibilidad h WHERE h.disponibilidad.id = :did", HorarioDisponibilidad.class)
                .setParameter("did", disponibilidadId)
                .getResultList();
    }
}

