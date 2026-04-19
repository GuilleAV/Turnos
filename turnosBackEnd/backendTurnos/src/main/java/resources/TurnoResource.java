package resources;

import backendturnos.models.Servicio;
import backendturnos.models.Turno;
import backendturnos.models.Disponibilidad.DiaSemana;
import backendturnos.repository.ServicioRepository;
import backendturnos.repository.TurnoRepository;
import backendturnos.repository.DisponibilidadRepository;
import resources.dto.TurnoDTO;

import javax.ejb.EJB;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Path("turnos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TurnoResource {

    @EJB
    private TurnoRepository turnoRepo;

    @EJB
    private ServicioRepository servicioRepo;

    @EJB
    private DisponibilidadRepository disponibilidadRepo;

    @POST
    public Response createTurno(TurnoDTO dto) {
        try {
            Turno t = new Turno();
            t.setNombreCliente(dto.nombreCliente);
            t.setTelefono(dto.telefono);
            t.setDireccion(dto.direccion);
            t.setLocalidad(dto.localidad);
            if (dto.servicioIds == null || dto.servicioIds.isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST).entity("Se requiere al menos un servicio").build();
            }
            List<Servicio> servicios = new ArrayList<>();
            Integer proveedorId = null;
            for (Integer sid : dto.servicioIds) {
                Servicio s = servicioRepo.find(sid);
                if (s == null) return Response.status(Response.Status.BAD_REQUEST).entity("Servicio no encontrado id=" + sid).build();
                servicios.add(s);
                if (proveedorId == null) proveedorId = s.getUsuario() != null ? s.getUsuario().getId() : null;
                else {
                    Integer owner = s.getUsuario() != null ? s.getUsuario().getId() : null;
                    if (!java.util.Objects.equals(proveedorId, owner)) {
                        return Response.status(Response.Status.BAD_REQUEST).entity("Todos los servicios del turno deben pertenecer al mismo proveedor/usuario").build();
                    }
                }
            }
            t.setServicios(servicios);
            t.setFecha(LocalDate.parse(dto.fecha));
            t.setHora(LocalTime.parse(dto.hora));
            if (dto.estado != null) {
                t.setEstado(Turno.Estado.valueOf(dto.estado));
            }

            // validar disponibilidad del proveedor
            if (proveedorId != null) {
                DiaSemana dia = DiaSemana.valueOf(t.getFecha().getDayOfWeek().name());
                boolean disponible = disponibilidadRepo.isHoraDisponible(proveedorId, dia, t.getHora());
                if (!disponible) {
                    return Response.status(Response.Status.CONFLICT).entity("El proveedor no está disponible en la fecha/hora solicitada").build();
                }
            }

            // check conflicts
            if (turnoRepo.existsConflictingTurno(t)) {
                return Response.status(Response.Status.CONFLICT).entity("Existe un turno conflictivo para la misma fecha/hora y servicio").build();
            }

            turnoRepo.create(t);
            dto.id = t.getId();
            return Response.status(Response.Status.CREATED).entity(dto).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(ex.getMessage()).build();
        }
    }

    @GET
    public Response listAll() {
        List<Turno> all = turnoRepo.findAll();
        return Response.ok(all).build();
    }

    @GET
    @Path("{id}")
    public Response getById(@PathParam("id") Integer id) {
        Turno t = turnoRepo.find(id);
        if (t == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(t).build();
    }

    @GET
    @Path("fecha/{fecha}")
    public Response getByFecha(@PathParam("fecha") String fecha) {
        LocalDate f = LocalDate.parse(fecha);
        List<Turno> res = turnoRepo.findByFecha(f);
        return Response.ok(res).build();
    }
}
