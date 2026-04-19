package resources.dto;

import java.util.List;

public class TurnoDTO {

    public Integer id;
    public String nombreCliente;
    public String telefono;
    public String direccion;
    public String localidad;
    public List<Integer> servicioIds; // ids de servicios
    public String fecha; // ISO yyyy-MM-dd
    public String hora;  // HH:mm
    public String estado; // PENDIENTE, CONFIRMADO, FINALIZADO, CANCELADO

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

    public List<Integer> getServicioIds() {
        return servicioIds;
    }

    public void setServicioIds(List<Integer> servicioIds) {
        this.servicioIds = servicioIds;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getHora() {
        return hora;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

}
