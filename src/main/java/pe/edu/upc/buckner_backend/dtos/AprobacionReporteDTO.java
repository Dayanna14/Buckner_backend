package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class AprobacionReporteDTO {

    private Long idAprobacionReporte;

    @NotNull(message = "El reporte mensual (idReporte) es obligatorio.")
    private Long idReporte;

    @NotNull(message = "La usuaria (idAprobadoPor) es obligatorio.")
    private Long idAprobadoPor;

    private String apodoAprobadoPor;

    private LocalDateTime fecha;

    @NotBlank(message = "El campo estado es obligatorio.")
    private String estado;

    private String observacion;

    public Long getIdAprobacionReporte() {
        return idAprobacionReporte;
    }

    public void setIdAprobacionReporte(Long idAprobacionReporte) {
        this.idAprobacionReporte = idAprobacionReporte;
    }

    public Long getIdReporte() {
        return idReporte;
    }

    public void setIdReporte(Long idReporte) {
        this.idReporte = idReporte;
    }

    public Long getIdAprobadoPor() {
        return idAprobadoPor;
    }

    public void setIdAprobadoPor(Long idAprobadoPor) {
        this.idAprobadoPor = idAprobadoPor;
    }

    public String getApodoAprobadoPor() {
        return apodoAprobadoPor;
    }

    public void setApodoAprobadoPor(String apodoAprobadoPor) {
        this.apodoAprobadoPor = apodoAprobadoPor;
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
