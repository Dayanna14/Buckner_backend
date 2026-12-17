package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ZonaDTOInsert {
    private Long idZona;

    @NotBlank(message = "El nombre de la zona es obligatorio.")
    private String nombre;

    private String descripcion;

    @NotBlank(message = "La frecuencia de limpieza es obligatoria.")
    private String frecuencia;

    @NotNull(message = "El estado activo es obligatorio.")
    private Boolean activa;

    private BigDecimal esfuerzoEstimado;

    private Boolean agrupable;


    public Long getIdZona() {
        return idZona;
    }

    public void setIdZona(Long idZona) {
        this.idZona = idZona;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getFrecuencia() {
        return frecuencia;
    }

    public void setFrecuencia(String frecuencia) {
        this.frecuencia = frecuencia;
    }

    public Boolean getActiva() {
        return activa;
    }

    public void setActiva(Boolean activa) {
        this.activa = activa;
    }

    public BigDecimal getEsfuerzoEstimado() {
        return esfuerzoEstimado;
    }

    public void setEsfuerzoEstimado(BigDecimal esfuerzoEstimado) {
        this.esfuerzoEstimado = esfuerzoEstimado;
    }

    public Boolean getAgrupable() {
        return agrupable;
    }

    public void setAgrupable(Boolean agrupable) {
        this.agrupable = agrupable;
    }
}
