package backendturnos.repository;

import backendturnos.models.Usuario;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class UsuarioRepository {

    @PersistenceContext
    private EntityManager em;

    public Usuario create(Usuario u) {
        em.persist(u);
        return u;
    }

    public Usuario update(Usuario u) {
        return em.merge(u);
    }

    public void delete(Integer id) {
        Usuario u = em.find(Usuario.class, id);
        if (u != null) em.remove(u);
    }

    public Usuario find(Integer id) { return em.find(Usuario.class, id); }

    public List<Usuario> findAll() {
        return em.createQuery("SELECT u FROM Usuario u", Usuario.class).getResultList();
    }
}

