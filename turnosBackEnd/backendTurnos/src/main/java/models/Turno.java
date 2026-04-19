package backendturnos.models;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;
import java.util.List;
import java.util.ArrayList;
import javax.persistence.*;
import javax.validation.constraints.*;
import models.LocalDateAttributeConverter;

@Entity
@Table(name = "turnos")
public class Turno extends Auditable implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Estado {
        PENDIENTE, CONFIRMADO, FINALIZADO, CANCELADO
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull
    @Size(max = 200)
    @Column(name = "nombre_cliente", length = 200, nullable = false)
    private String nombreCliente;

    @NotNull
    @Size(max = 50)
    @Column(name = "telefono", length = 50, nullable = false)
    private String telefono;

    @Size(max = 255)
    @Column(name = "direccion", length = 255)
    private String direccion;

    @Size(max = 100)
    @Column(name = "localidad", length = 100)
    private String localidad;

    // Relación: un Turno puede incluir varios Servicios
    @ManyToMany
    @JoinTable(name = "turnos_servicios",
            joinColumns = @JoinColumn(name = "turno_id"),
            inverseJoinColumns = @JoinColumn(name = "servicio_id"))
    @Size(min = 1)
    private List<Servicio> servicios = new ArrayList<>();

    @NotNull
    @Convert(converter = LocalDateAttributeConverter.class)
    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @NotNull
    @Convert(converter = LocalTimeAttributeConverter.class)
    @Column(name = "hora", nullable = false)
    private LocalTime hora;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", length = 20, nullable = false)
    private Estado estado = Estado.PENDIENTE;

    public Turno() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getLocalidad() {
        return localidad;
    }

    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    public List<Servicio> getServicios() {
        return servicios;
    }

    public void setServicios(List<Servicio> servicios) {
        this.servicios.clear();
        if (servicios != null) {
            this.servicios.addAll(servicios);
        }
    }

    public void addServicio(Servicio servicio) {
        if (servicio != null) {
            this.servicios.add(servicio);
        }
    }

    public void removeServicio(Servicio servicio) {
        this.servicios.remove(servicio);
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Turno turno = (Turno) o;
        return Objects.equals(id, turno.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Turno{"
                + "id=" + id
                + ", nombreCliente='" + nombreCliente + '\''
                + ", telefono='" + telefono + '\''
                + ", direccion='" + direccion + '\''
                + ", localidad='" + localidad + '\''
                + ", serviciosCount=" + (servicios != null ? servicios.size() : 0)
                + ", fecha=" + fecha
                + ", hora=" + hora
                + ", estado=" + estado
                + '}';
    }
}
