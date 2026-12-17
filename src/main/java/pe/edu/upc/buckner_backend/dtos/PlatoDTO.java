package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class PlatoDTO {
    private Long idPlato;

    @NotBlank(message = "El nombre del plato es obligatorio.")
    private String nombre;

    @NotBlank(message = "El tipo de proteína es obligatorio.")
    private String tipoProteina;

    @NotNull(message = "El estado activo es obligatorio.")
    private Boolean activo;

    @NotNull(message = "El indicador de IA es obligatorio.")
    private Boolean sugeridoPorIa = false;

    public Long getIdPlato() {
        return idPlato;
    }

    public void setIdPlato(Long idPlato) {
        this.idPlato = idPlato;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipoProteina() {
        return tipoProteina;
    }

    public void setTipoProteina(String tipoProteina) {
        this.tipoProteina = tipoProteina;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public Boolean getSugeridoPorIa() {
        return sugeridoPorIa;
    }

    public void setSugeridoPorIa(Boolean sugeridoPorIa) {
        this.sugeridoPorIa = sugeridoPorIa;
    }
}
