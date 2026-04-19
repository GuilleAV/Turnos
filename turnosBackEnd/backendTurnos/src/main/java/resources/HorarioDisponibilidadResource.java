package resources;

import backendturnos.models.Disponibilidad;
import backendturnos.models.HorarioDisponibilidad;
import backendturnos.repository.DisponibilidadRepository;
import backendturnos.repository.HorarioDisponibilidadRepository;
import resources.dto.HorarioDTO;

import javax.ejb.EJB;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.time.LocalTime;
import java.util.List;

@Path("horarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class HorarioDisponibilidadResource {

    @EJB
    private HorarioDisponibilidadRepository horarioRepo;

    @EJB
    private DisponibilidadRepository disponibilidadRepo;

    @POST
    public Response createHorario(HorarioDTO dto) {
        try {
            Disponibilidad d = disponibilidadRepo.find(dto.disponibilidadId);
            if (d == null) return Response.status(Response.Status.BAD_REQUEST).entity("Disponibilidad no encontrada id=" + dto.disponibilidadId).build();

            // Validar que la disponibilidad esté abierta
            if (d.getAbierto() == null || !d.getAbierto()) {
                return Response.status(Response.Status.CONFLICT).entity("No se pueden agregar horarios a una disponibilidad cerrada").build();
            }

            LocalTime inicio = LocalTime.parse(dto.horaInicio);
            LocalTime fin = LocalTime.parse(dto.horaFin);
            // Validación básica de rango
            if (!inicio.isBefore(fin)) {
                return Response.status(Response.Status.BAD_REQUEST).entity("horaInicio debe ser anterior a horaFin").build();
            }

            // Validar que no se solape con horarios existentes para la misma disponibilidad
            List<HorarioDisponibilidad> existentes = horarioRepo.findByDisponibilidadId(d.getId());
            for (HorarioDisponibilidad hEx : existentes) {
                LocalTime s = hEx.getHoraInicio();
                LocalTime e = hEx.getHoraFin();
                // Si (inicio < e) && (fin > s) => hay solapamiento
                if (inicio.isBefore(e) && fin.isAfter(s)) {
                    return Response.status(Response.Status.CONFLICT).entity("El horario solapa con un horario existente: " + s + "-" + e).build();
                }
            }

            HorarioDisponibilidad h = new HorarioDisponibilidad();
            h.setDisponibilidad(d);
            h.setHoraInicio(inicio);
            h.setHoraFin(fin);
            horarioRepo.create(h);
            dto.id = h.getId();
            return Response.status(Response.Status.CREATED).entity(dto).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(ex.getMessage()).build();
        }
    }

    @GET
    public Response listAll() {
        // list all not implemented - clients should query by disponibilidad
        return Response.ok().build();
    }

    @GET
    @Path("disponibilidad/{id}")
    public Response getByDisponibilidad(@PathParam("id") Integer id) {
        List<HorarioDisponibilidad> res = horarioRepo.findByDisponibilidadId(id);
        return Response.ok(res).build();
    }

    @DELETE
    @Path("{id}")
    public Response delete(@PathParam("id") Integer id) {
        horarioRepo.delete(id);
        return Response.noContent().build();
    }
}
