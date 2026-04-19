package resources;

import backendturnos.models.Usuario;
import backendturnos.repository.UsuarioRepository;

import javax.ejb.EJB;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("usuarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UsuarioResource {

    @EJB
    private UsuarioRepository usuarioRepo;

    @POST
    public Response createUsuario(Usuario usuario) {
        usuarioRepo.create(usuario);
        return Response.status(Response.Status.CREATED).entity(usuario).build();
    }

    @GET
    public Response listAll() {
        List<Usuario> all = usuarioRepo.findAll();
        return Response.ok(all).build();
    }

    @GET
    @Path("{id}")
    public Response getById(@PathParam("id") Integer id) {
        Usuario u = usuarioRepo.find(id);
        if (u == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(u).build();
    }

    @PUT
    @Path("{id}")
    public Response update(@PathParam("id") Integer id, Usuario usuario) {
        Usuario existing = usuarioRepo.find(id);
        if (existing == null) return Response.status(Response.Status.NOT_FOUND).build();
        usuario.setId(id);
        Usuario updated = usuarioRepo.update(usuario);
        return Response.ok(updated).build();
    }

    @DELETE
    @Path("{id}")
    public Response delete(@PathParam("id") Integer id) {
        usuarioRepo.delete(id);
        return Response.noContent().build();
    }

    @POST
    @Path("{id}/initDisponibilidades")
    public Response initDisponibilidades(@PathParam("id") Integer id, @QueryParam("abierto") @DefaultValue("false") boolean abierto) {
        Usuario u = usuarioRepo.find(id);
        if (u == null) return Response.status(Response.Status.NOT_FOUND).build();
        u.initDisponibilidades(abierto);
        usuarioRepo.update(u);
        return Response.ok(u.getDisponibilidades()).build();
    }
}

