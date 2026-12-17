package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class PropuestaDelegacionDTO {

    private Long idPropuesta;

    @NotNull(message = "La usuaria (idCandidata) es obligatorio.")
    private Long idCandidata;

    private String apodoCandidata;

    @NotNull(message = "El campo fechaPropuesta es obligatorio.")
    private LocalDate fechaPropuesta;

    private String estado;

    private Long idRegistradoPor;

    private String apodoRegistradoPor;

    private String observacion;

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

    public LocalDate getFechaPropuesta() {
        return fechaPropuesta;
    }

    public void setFechaPropuesta(LocalDate fechaPropuesta) {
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

    public String getApodoRegistradoPor() {
        return apodoRegistradoPor;
    }

    public void setApodoRegistradoPor(String apodoRegistradoPor) {
        this.apodoRegistradoPor = apodoRegistradoPor;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
}
