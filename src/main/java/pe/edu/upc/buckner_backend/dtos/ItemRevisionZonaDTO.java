package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ItemRevisionZonaDTO {
    private Long idItem;

    @NotBlank(message = "La descripción del ítem es obligatoria.")
    private String descripcion;

    @NotNull(message = "El campo obligatorio es requerido.")
    private Boolean obligatorio;

    @NotNull(message = "El campo activo es requerido.")
    private Boolean activo;

    @NotNull(message = "El id de la zona es obligatorio.")
    private Long idZona;

    public Long getIdItem() {
        return idItem;
    }

    public void setIdItem(Long idItem) {
        this.idItem = idItem;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Boolean getObligatorio() {
        return obligatorio;
    }

    public void setObligatorio(Boolean obligatorio) {
        this.obligatorio = obligatorio;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public Long getIdZona() {
        return idZona;
    }

    public void setIdZona(Long idZona) {
        this.idZona = idZona;
    }
}
