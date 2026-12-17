package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class VersionRecetaDTO {

    private Long idVersion;

    @NotNull(message = "El plato (idPlato) es obligatorio.")
    private Long idPlato;

    @NotNull(message = "El campo version es obligatorio.")
    private Integer version;

    @NotNull(message = "El campo fechaInicio es obligatorio.")
    private LocalDate fechaInicio;

    private String estado;

    public Long getIdVersion() {
        return idVersion;
    }

    public void setIdVersion(Long idVersion) {
        this.idVersion = idVersion;
    }

    public Long getIdPlato() {
        return idPlato;
    }

    public void setIdPlato(Long idPlato) {
        this.idPlato = idPlato;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
