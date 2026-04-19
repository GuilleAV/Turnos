package resources;

import backendturnos.models.Servicio;
import backendturnos.models.Usuario;
import backendturnos.repository.ServicioRepository;
import backendturnos.repository.UsuarioRepository;
import resources.dto.ServicioDTO;

import javax.ejb.EJB;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Path("servicios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ServicioResource {

    @EJB
    private ServicioRepository servicioRepo;

    @EJB
    private UsuarioRepository usuarioRepo;

    private ServicioDTO toDto(Servicio s) {
        if (s == null) return null;
        ServicioDTO dto = new ServicioDTO();
        dto.setId(s.getId());
        dto.setNombreServicio(s.getNombreServicio());
        dto.setPrecio(s.getPrecio());
        dto.setMinutos(s.getMinutos());
        dto.setUsuarioId(s.getUsuario() != null ? s.getUsuario().getId() : null);
        return dto;
    }

    @POST
    public Response createServicio(ServicioDTO dto) {
        try {
            Servicio s = new Servicio();
            s.setNombreServicio(dto.getNombreServicio());
            if (dto.getPrecio() != null) s.setPrecio(dto.getPrecio());
            s.setMinutos(dto.getMinutos() != null ? dto.getMinutos() : 0);
            if (dto.getUsuarioId() != null) {
                Usuario u = usuarioRepo.find(dto.getUsuarioId());
                if (u == null) return Response.status(Response.Status.BAD_REQUEST).entity("Usuario no encontrado id=" + dto.getUsuarioId()).build();
                s.setUsuario(u);
            }
            servicioRepo.create(s);
            ServicioDTO result = toDto(s);
            return Response.status(Response.Status.CREATED).entity(result).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(ex.getMessage()).build();
        }
    }

    @GET
    public Response listAll() {
        List<Servicio> all = servicioRepo.findAll();
        List<ServicioDTO> dtos = all.stream().map(this::toDto).collect(Collectors.toList());
        return Response.ok(dtos).build();
    }

    @GET
    @Path("{id}")
    public Response getById(@PathParam("id") Integer id) {
        Servicio s = servicioRepo.find(id);
        if (s == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(toDto(s)).build();
    }

    @PUT
    @Path("{id}")
    public Response update(@PathParam("id") Integer id, ServicioDTO dto) {
        Servicio existing = servicioRepo.find(id);
        if (existing == null) return Response.status(Response.Status.NOT_FOUND).build();
        existing.setNombreServicio(dto.getNombreServicio());
        if (dto.getPrecio() != null) existing.setPrecio(dto.getPrecio());
        existing.setMinutos(dto.getMinutos() != null ? dto.getMinutos() : existing.getMinutos());
        if (dto.getUsuarioId() != null) {
            Usuario u = usuarioRepo.find(dto.getUsuarioId());
            if (u == null) return Response.status(Response.Status.BAD_REQUEST).entity("Usuario no encontrado id=" + dto.getUsuarioId()).build();
            existing.setUsuario(u);
        }
        Servicio updated = servicioRepo.update(existing);
        return Response.ok(toDto(updated)).build();
    }

    @DELETE
    @Path("{id}")
    public Response delete(@PathParam("id") Integer id) {
        servicioRepo.delete(id);
        return Response.noContent().build();
    }
}
