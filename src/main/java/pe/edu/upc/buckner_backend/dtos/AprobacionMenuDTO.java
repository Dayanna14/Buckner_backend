package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class AprobacionMenuDTO {

    private Long idAprobacion;

    @NotNull(message = "El menú semanal (idMenuSemanal) es obligatorio.")
    private Long idMenuSemanal;

    @NotNull(message = "La usuaria (idRegistradoPor) es obligatorio.")
    private Long idRegistradoPor;

    private String apodoRegistradoPor;

    private LocalDateTime fecha;

    @NotBlank(message = "El campo estado es obligatorio.")
    private String estado;

    private String observacion;

    public Long getIdAprobacion() {
        return idAprobacion;
    }

    public void setIdAprobacion(Long idAprobacion) {
        this.idAprobacion = idAprobacion;
    }

    public Long getIdMenuSemanal() {
        return idMenuSemanal;
    }

    public void setIdMenuSemanal(Long idMenuSemanal) {
        this.idMenuSemanal = idMenuSemanal;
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

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
}
