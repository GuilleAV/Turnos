package backendturnos.models;

import java.io.Serializable;
import java.util.Objects;
import java.util.List;
import java.util.ArrayList;
import javax.persistence.*;
import javax.validation.constraints.*;

@Entity
@Table(name = "disponibilidades", uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "dia"}))
public class Disponibilidad extends Auditable implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    public enum DiaSemana {
        LUNES, MARTES, MIERCOLES, JUEVES, VIERNES, SABADO, DOMINGO
    }

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "dia", length = 20, nullable = false)
    private DiaSemana dia;

    @NotNull
    @Column(name = "abierto", nullable = false)
    private Boolean abierto;

    // Nueva relación: una Disponibilidad puede tener múltiples franjas horarias
    @OneToMany(mappedBy = "disponibilidad", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HorarioDisponibilidad> horarios = new ArrayList<>();

    public Disponibilidad() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public DiaSemana getDia() { return dia; }
    public void setDia(DiaSemana dia) { this.dia = dia; }

    public Boolean getAbierto() { return abierto; }
    public void setAbierto(Boolean abierto) { this.abierto = abierto; }

    public List<HorarioDisponibilidad> getHorarios() { return horarios; }
    public void setHorarios(List<HorarioDisponibilidad> horarios) {
        this.horarios.clear();
        if (horarios != null) {
            for (HorarioDisponibilidad h : horarios) addHorario(h);
        }
    }

    public void addHorario(HorarioDisponibilidad horario) {
        horarios.add(horario);
        horario.setDisponibilidad(this);
    }

    public void removeHorario(HorarioDisponibilidad horario) {
        horarios.remove(horario);
        horario.setDisponibilidad(null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Disponibilidad that = (Disponibilidad) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Disponibilidad{" +
                "id=" + id +
                ", usuarioId=" + (usuario != null ? usuario.getId() : null) +
                ", dia=" + dia +
                ", abierto=" + abierto +
                ", horariosCount=" + (horarios != null ? horarios.size() : 0) +
                '}';
    }
}
