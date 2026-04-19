package backendturnos.repository;

import backendturnos.models.Servicio;
import backendturnos.models.Turno;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.time.LocalTime;

@Stateless
public class TurnoRepository {

    @PersistenceContext
    private EntityManager em;

    public Turno create(Turno turno) {
        em.persist(turno);
        return turno;
    }

    public Turno update(Turno turno) {
        return em.merge(turno);
    }

    public void delete(Integer id) {
        Turno t = em.find(Turno.class, id);
        if (t != null) em.remove(t);
    }

    public Turno find(Integer id) {
        return em.find(Turno.class, id);
    }

    public List<Turno> findAll() {
        return em.createQuery("SELECT t FROM Turno t", Turno.class).getResultList();
    }

    public List<Turno> findByFecha(LocalDate fecha) {
        return em.createQuery("SELECT t FROM Turno t WHERE t.fecha = :f", Turno.class)
                .setParameter("f", fecha)
                .getResultList();
    }

    public List<Turno> findByFechaAndHora(LocalDate fecha, LocalTime hora) {
        return em.createQuery("SELECT t FROM Turno t WHERE t.fecha = :f AND t.hora = :h", Turno.class)
                .setParameter("f", fecha)
                .setParameter("h", hora)
                .getResultList();
    }

    /**
     * Comprueba si existe un turno que coincida en fecha/hora y comparta al menos uno de los servicios del turno dado.
     * Excluye el propio turno por id (útil al actualizar).
     */
    public boolean existsConflictingTurno(Turno turno) {
        if (turno == null || turno.getServicios() == null || turno.getServicios().isEmpty()) return false;
        List<Integer> serviceIds = turno.getServicios().stream()
                .map(Servicio::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (serviceIds.isEmpty()) return false;

        Long count = em.createQuery(
                        "SELECT COUNT(t) FROM Turno t JOIN t.servicios s WHERE t.fecha = :f AND t.hora = :h AND s.id IN :sids AND (:id IS NULL OR t.id <> :id)",
                        Long.class)
                .setParameter("f", turno.getFecha())
                .setParameter("h", turno.getHora())
                .setParameter("sids", serviceIds)
                .setParameter("id", turno.getId())
                .getSingleResult();
        return count != null && count > 0;
    }
}
