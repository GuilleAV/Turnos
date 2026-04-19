package backendturnos.models;

import javax.persistence.*;
import java.time.LocalDateTime;

@MappedSuperclass
public abstract class Auditable {

    @Convert(converter = LocalDateTimeAttributeConverter.class)
    @Column(name = "fecha_alta", updatable = false)
    private LocalDateTime fechaAlta;

    @Convert(converter = LocalDateTimeAttributeConverter.class)
    @Column(name = "fecha_modificacion")
    private LocalDateTime fechaModificacion;

    @PrePersist
    protected void onCreate() {
        this.fechaAlta = LocalDateTime.now();
        this.fechaModificacion = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.fechaModificacion = LocalDateTime.now();
    }

    public LocalDateTime getFechaAlta() { return fechaAlta; }
    public void setFechaAlta(LocalDateTime fechaAlta) { this.fechaAlta = fechaAlta; }

    public LocalDateTime getFechaModificacion() { return fechaModificacion; }
    public void setFechaModificacion(LocalDateTime fechaModificacion) { this.fechaModificacion = fechaModificacion; }
}

