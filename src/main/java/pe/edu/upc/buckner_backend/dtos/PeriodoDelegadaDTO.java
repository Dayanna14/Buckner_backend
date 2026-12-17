package pe.edu.upc.buckner_backend.dtos;

import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class PeriodoDelegadaDTO {
    private Long idPeriodo;

    @NotNull(message = "La fecha de inicio es obligatoria.")
    private LocalDate fechaInicio;

    @NotNull(message = "La fecha de fin es obligatoria.")
    private LocalDate fechaFin;

    @NotBlank(message = "El estado del período es obligatorio.")
    private String estado;

    private String motivoCambio;

    @NotNull(message = "El id de usuario es obligatorio.")
    private Long idUsuario;

    private LocalDate fechaFinEfectiva;

    private Long idRegistradoPor;

    private LocalDateTime fechaRegistro;


    public Long getIdPeriodo() {
        return idPeriodo;
    }

    public void setIdPeriodo(Long idPeriodo) {
        this.idPeriodo = idPeriodo;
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

    public String getMotivoCambio() {
        return motivoCambio;
    }

    public void setMotivoCambio(String motivoCambio) {
        this.motivoCambio = motivoCambio;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public LocalDate getFechaFinEfectiva() {
        return fechaFinEfectiva;
    }

    public void setFechaFinEfectiva(LocalDate fechaFinEfectiva) {
        this.fechaFinEfectiva = fechaFinEfectiva;
    }

    public Long getIdRegistradoPor() {
        return idRegistradoPor;
    }

    public void setIdRegistradoPor(Long idRegistradoPor) {
        this.idRegistradoPor = idRegistradoPor;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}
