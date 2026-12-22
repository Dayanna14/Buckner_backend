package pe.edu.upc.buckner_backend.dtos;

import java.time.LocalDate;

// HU-098: una responsabilidad de la beneficiaria que egresa (cumplida, pendiente o reasignada)
public class PendienteEgresoDTO {

    private String tipo;

    private Long id;

    private String detalle;

    private LocalDate fecha;

    private String estado;

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
