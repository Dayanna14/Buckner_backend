package pe.edu.upc.buckner_backend.dtos;

import java.time.LocalDateTime;

public class PropuestaDelegacionDTO {
    private Long idPropuesta;
    private Long idCandidata;
    private String apodoCandidata;
    private LocalDateTime fechaPropuesta;
    private String estado;
    private Long idRegistradoPor;
    private String observacion;
    private String decididoPor;
    private LocalDateTime fechaDecision;

    public Long getIdPropuesta() {
        return idPropuesta;
    }

    public void setIdPropuesta(Long idPropuesta) {
        this.idPropuesta = idPropuesta;
    }

    public Long getIdCandidata() {
        return idCandidata;
    }

    public void setIdCandidata(Long idCandidata) {
        this.idCandidata = idCandidata;
    }

    public String getApodoCandidata() {
        return apodoCandidata;
    }

    public void setApodoCandidata(String apodoCandidata) {
        this.apodoCandidata = apodoCandidata;
    }

    public LocalDateTime getFechaPropuesta() {
        return fechaPropuesta;
    }

    public void setFechaPropuesta(LocalDateTime fechaPropuesta) {
        this.fechaPropuesta = fechaPropuesta;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Long getIdRegistradoPor() {
        return idRegistradoPor;
    }

    public void setIdRegistradoPor(Long idRegistradoPor) {
        this.idRegistradoPor = idRegistradoPor;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public String getDecididoPor() {
        return decididoPor;
    }

    public void setDecididoPor(String decididoPor) {
        this.decididoPor = decididoPor;
    }

    public LocalDateTime getFechaDecision() {
        return fechaDecision;
    }

    public void setFechaDecision(LocalDateTime fechaDecision) {
        this.fechaDecision = fechaDecision;
    }
}
