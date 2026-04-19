package backendturnos.repository;

import backendturnos.models.Disponibilidad;
import backendturnos.models.Disponibilidad.DiaSemana;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.time.LocalTime;

@Stateless
public class DisponibilidadRepository {

    @PersistenceContext
    private EntityManager em;

    public Disponibilidad create(Disponibilidad d) {
        em.persist(d);
        return d;
    }

    public Disponibilidad update(Disponibilidad d) { return em.merge(d); }

    public void delete(Integer id) {
        Disponibilidad d = em.find(Disponibilidad.class, id);
        if (d != null) em.remove(d);
    }

    public Disponibilidad find(Integer id) { return em.find(Disponibilidad.class, id); }

    public List<Disponibilidad> findAll() {
        return em.createQuery("SELECT d FROM Disponibilidad d", Disponibilidad.class).getResultList();
    }

    public List<Disponibilidad> findByUsuarioId(Integer usuarioId) {
        return em.createQuery("SELECT d FROM Disponibilidad d WHERE d.usuario.id = :uid", Disponibilidad.class)
                .setParameter("uid", usuarioId)
                .getResultList();
    }

    public Disponibilidad findByUsuarioAndDia(Integer usuarioId, DiaSemana dia) {
        List<Disponibilidad> res = em.createQuery("SELECT d FROM Disponibilidad d WHERE d.usuario.id = :uid AND d.dia = :dia", Disponibilidad.class)
                .setParameter("uid", usuarioId)
                .setParameter("dia", dia)
                .getResultList();
        return res.isEmpty() ? null : res.get(0);
    }

    /**
     * Comprueba si para un usuario y día dado existe una franja horaria que contenga la hora.
     * Requiere que la disponibilidad del día esté marcada como abierto y que exista un horario que contenga `hora`.
     */
    public boolean isHoraDisponible(Integer usuarioId, DiaSemana dia, LocalTime hora) {
        Long count = em.createQuery(
                "SELECT COUNT(h) FROM HorarioDisponibilidad h WHERE h.disponibilidad.usuario.id = :uid AND h.disponibilidad.dia = :dia AND h.disponibilidad.abierto = true AND :hora >= h.horaInicio AND :hora < h.horaFin",
                Long.class)
                .setParameter("uid", usuarioId)
                .setParameter("dia", dia)
                .setParameter("hora", hora)
                .getSingleResult();
        return count != null && count > 0;
    }
}
