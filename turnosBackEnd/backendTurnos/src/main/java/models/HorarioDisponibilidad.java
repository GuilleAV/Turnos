package backendturnos.models;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.Objects;
import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Entity
@Table(name = "horarios_disponibilidad")
public class HorarioDisponibilidad extends Auditable implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disponibilidad_id", nullable = false)
    private Disponibilidad disponibilidad;

    @NotNull
    @Convert(converter = LocalTimeAttributeConverter.class)
    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @NotNull
    @Convert(converter = LocalTimeAttributeConverter.class)
    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    public HorarioDisponibilidad() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Disponibilidad getDisponibilidad() { return disponibilidad; }
    public void setDisponibilidad(Disponibilidad disponibilidad) { this.disponibilidad = disponibilidad; }

    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }

    public LocalTime getHoraFin() { return horaFin; }
    public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }

    @PrePersist
    @PreUpdate
    private void validate() {
        if (horaInicio == null || horaFin == null) {
            throw new IllegalArgumentException("horaInicio y horaFin no pueden ser nulas");
        }
        if (!horaInicio.isBefore(horaFin)) {
            throw new IllegalArgumentException("horaInicio debe ser anterior a horaFin");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        HorarioDisponibilidad that = (HorarioDisponibilidad) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "HorarioDisponibilidad{" +
                "id=" + id +
                ", disponibilidadId=" + (disponibilidad != null ? disponibilidad.getId() : null) +
                ", horaInicio=" + horaInicio +
                ", horaFin=" + horaFin +
                '}';
    }
}
