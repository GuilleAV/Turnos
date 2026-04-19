package backendturnos.models;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.constraints.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

@Entity
@Table(name = "usuarios")
public class Usuario extends Auditable implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull
    @Size(max = 50)
    @Column(name = "nombre_usuario", length = 50, nullable = false, unique = true)
    private String nombreUsuario;

    // La contraseña la generas tú; aquí se guarda tal cual se le asigne.
    @NotNull
    @Size(max = 255)
    @Column(name = "password", length = 255, nullable = false)
    private String password;

    // Campo único que contiene nombre y apellido en una sola cadena
    @NotNull
    @Size(max = 200)
    @Column(name = "nombre_completo", length = 200, nullable = false)
    private String nombreCompleto;

    // rol y estado se gestionan en la base de datos; aquí se guardan como texto
    @NotNull
    @Size(max = 50)
    @Column(name = "rol", length = 50, nullable = false)
    private String rol;

    @NotNull
    @Size(max = 50)
    @Column(name = "estado", length = 50, nullable = false)
    private String estado;

    // Nueva relación: un Usuario puede tener varios Servicios
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Servicio> servicios = new ArrayList<>();

    // Nueva relación: un Usuario puede tener varias Disponibilidades (7 días)
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Disponibilidad> disponibilidades = new ArrayList<>();

    public Usuario() {}

    // ...existing code (getters/setters anteriores)...
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    // Getters/Setters para servicios
    public List<Servicio> getServicios() { return servicios; }
    public void setServicios(List<Servicio> servicios) {
        this.servicios.clear();
        if (servicios != null) {
            for (Servicio s : servicios) {
                addServicio(s);
            }
        }
    }

    // Métodos auxiliares para mantener la relación bidireccional
    public void addServicio(Servicio servicio) {
        servicios.add(servicio);
        servicio.setUsuario(this);
    }

    public void removeServicio(Servicio servicio) {
        servicios.remove(servicio);
        servicio.setUsuario(null);
    }

    public List<Disponibilidad> getDisponibilidades() { return disponibilidades; }
    public void setDisponibilidades(List<Disponibilidad> disponibilidades) {
        this.disponibilidades.clear();
        if (disponibilidades != null) {
            for (Disponibilidad d : disponibilidades) addDisponibilidad(d);
        }
    }

    public void addDisponibilidad(Disponibilidad disponibilidad) {
        disponibilidades.add(disponibilidad);
        disponibilidad.setUsuario(this);
    }

    public void removeDisponibilidad(Disponibilidad disponibilidad) {
        disponibilidades.remove(disponibilidad);
        disponibilidad.setUsuario(null);
    }

    /**
     * Conveniencia: inicializa las 7 disponibilidades (LUNES..DOMINGO) con el estado por defecto.
     * Cada día se crea una entidad Disponibilidad; los días cerrados pueden dejarse sin horarios.
     */
    public void initDisponibilidades(boolean abiertoPorDefecto) {
        this.disponibilidades.clear();
        for (Disponibilidad.DiaSemana dia : Disponibilidad.DiaSemana.values()) {
            Disponibilidad d = new Disponibilidad();
            d.setDia(dia);
            d.setAbierto(abiertoPorDefecto);
            addDisponibilidad(d);
        }
    }

    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        if (!super.equals(object)) return false;
        Usuario usuario = (Usuario) object;
        return java.util.Objects.equals(id, usuario.id) && java.util.Objects.equals(nombreUsuario, usuario.nombreUsuario) && java.util.Objects.equals(password, usuario.password) && java.util.Objects.equals(nombreCompleto, usuario.nombreCompleto) && java.util.Objects.equals(rol, usuario.rol) && java.util.Objects.equals(estado, usuario.estado);
    }

    public int hashCode() {
        return Objects.hash(super.hashCode(), id, nombreUsuario, password, nombreCompleto, rol, estado);
    }

    @java.lang.Override
    public java.lang.String toString() {
        return "Usuario{" +
                "id=" + id +
                ", nombreUsuario='" + nombreUsuario + '\'' +
                ", password='" + password + '\'' +
                ", nombreCompleto='" + nombreCompleto + '\'' +
                ", rol='" + rol + '\'' +
                ", estado='" + estado + '\'' +
                '}';
    }
}
