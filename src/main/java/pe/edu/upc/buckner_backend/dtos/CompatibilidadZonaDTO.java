package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotNull;

public class CompatibilidadZonaDTO {

    private Long idCompatibilidad;

    @NotNull(message = "La zona (idZonaOrigen) es obligatorio.")
    private Long idZonaOrigen;

    @NotNull(message = "La zona (idZonaDestino) es obligatorio.")
    private Long idZonaDestino;

    @NotNull(message = "El campo permitida es obligatorio.")
    private Boolean permitida;

    public Long getIdCompatibilidad() {
        return idCompatibilidad;
    }

    public void setIdCompatibilidad(Long idCompatibilidad) {
        this.idCompatibilidad = idCompatibilidad;
    }

    public Long getIdZonaOrigen() {
        return idZonaOrigen;
    }

    public void setIdZonaOrigen(Long idZonaOrigen) {
        this.idZonaOrigen = idZonaOrigen;
    }

    public Long getIdZonaDestino() {
        return idZonaDestino;
    }

    public void setIdZonaDestino(Long idZonaDestino) {
        this.idZonaDestino = idZonaDestino;
    }

    public Boolean getPermitida() {
        return permitida;
    }

    public void setPermitida(Boolean permitida) {
        this.permitida = permitida;
    }
}
