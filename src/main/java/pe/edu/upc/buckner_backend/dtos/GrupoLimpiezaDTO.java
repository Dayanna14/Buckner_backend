package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.PositiveOrZero;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.math.BigDecimal;

public class GrupoLimpiezaDTO {

    private Long idGrupo;

    @NotBlank(message = "El campo nombre es obligatorio.")
    private String nombre;

    @NotNull(message = "El campo fechaInicio es obligatorio.")
    private LocalDate fechaInicio;

    private LocalDate fechaFin;

    @PositiveOrZero(message = "El esfuerzo no puede ser negativo.")
    private BigDecimal esfuerzoTotal;

    public Long getIdGrupo() {
        return idGrupo;
    }

    public void setIdGrupo(Long idGrupo) {
        this.idGrupo = idGrupo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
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

    public BigDecimal getEsfuerzoTotal() {
        return esfuerzoTotal;
    }

    public void setEsfuerzoTotal(BigDecimal esfuerzoTotal) {
        this.esfuerzoTotal = esfuerzoTotal;
    }
}
