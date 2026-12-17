package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;
public class ZonaDTOList {
    private Long idZona;
    private String nombre;
    private String frecuencia;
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
