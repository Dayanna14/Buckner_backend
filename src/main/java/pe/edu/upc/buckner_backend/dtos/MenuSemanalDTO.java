package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class MenuSemanalDTO {

    private Long idMenuSemanal;

    @NotNull(message = "El campo fechaInicio es obligatorio.")
    private LocalDate fechaInicio;

    @NotNull(message = "El campo fechaFin es obligatorio.")
    private LocalDate fechaFin;

    private String estado;

    private Integer version;

    @NotNull(message = "La usuaria (idGeneradoPor) es obligatorio.")
    private Long idGeneradoPor;

    private String apodoGeneradoPor;

    private LocalDateTime fechaPublicacion;

    private Boolean publicadoAutomatico;

    public Long getIdMenuSemanal() {
        return idMenuSemanal;
    }

    public void setIdMenuSemanal(Long idMenuSemanal) {
        this.idMenuSemanal = idMenuSemanal;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public Long getIdGeneradoPor() {
        return idGeneradoPor;
    }

    public void setIdGeneradoPor(Long idGeneradoPor) {
        this.idGeneradoPor = idGeneradoPor;
    }

    public String getApodoGeneradoPor() {
        return apodoGeneradoPor;
    }

    public void setApodoGeneradoPor(String apodoGeneradoPor) {
        this.apodoGeneradoPor = apodoGeneradoPor;
    }

    public LocalDateTime getFechaPublicacion() {
        return fechaPublicacion;
    }

    public void setFechaPublicacion(LocalDateTime fechaPublicacion) {
        this.fechaPublicacion = fechaPublicacion;
    }

    public Boolean getPublicadoAutomatico() {
        return publicadoAutomatico;
    }

    public void setPublicadoAutomatico(Boolean publicadoAutomatico) {
        this.publicadoAutomatico = publicadoAutomatico;
    }
}
