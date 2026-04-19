package resources;

import backendturnos.models.Disponibilidad;
import backendturnos.models.Usuario;
import backendturnos.repository.DisponibilidadRepository;
import backendturnos.repository.UsuarioRepository;
import resources.dto.DisponibilidadDTO;

import javax.ejb.EJB;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("disponibilidades")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DisponibilidadResource {

    @EJB
    private DisponibilidadRepository disponibilidadRepo;

    @EJB
    private UsuarioRepository usuarioRepo;

    @POST
    public Response createDisponibilidad(DisponibilidadDTO dto) {
        try {
            Usuario u = usuarioRepo.find(dto.usuarioId);
            if (u == null) return Response.status(Response.Status.BAD_REQUEST).entity("Usuario no encontrado id=" + dto.usuarioId).build();
            Disponibilidad d = new Disponibilidad();
            d.setUsuario(u);
            d.setDia(Disponibilidad.DiaSemana.valueOf(dto.dia));
            d.setAbierto(dto.abierto != null ? dto.abierto : false);
            disponibilidadRepo.create(d);
            dto.id = d.getId();
            return Response.status(Response.Status.CREATED).entity(dto).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(ex.getMessage()).build();
        }
    }

    @GET
    public Response listAll() {
        List<Disponibilidad> all = disponibilidadRepo.findAll();
        return Response.ok(all).build();
    }

    @GET
    @Path("{id}")
    public Response getById(@PathParam("id") Integer id) {
        Disponibilidad d = disponibilidadRepo.find(id);
        if (d == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(d).build();
    }

    @PUT
    @Path("{id}")
    public Response update(@PathParam("id") Integer id, DisponibilidadDTO dto) {
        Disponibilidad existing = disponibilidadRepo.find(id);
        if (existing == null) return Response.status(Response.Status.NOT_FOUND).build();
        if (dto.abierto != null) existing.setAbierto(dto.abierto);
        if (dto.dia != null) existing.setDia(Disponibilidad.DiaSemana.valueOf(dto.dia));
        disponibilidadRepo.update(existing);
        return Response.ok(existing).build();
    }

    @DELETE
    @Path("{id}")
    public Response delete(@PathParam("id") Integer id) {
        disponibilidadRepo.delete(id);
        return Response.noContent().build();
    }
}
