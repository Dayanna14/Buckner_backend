package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.*;

public class ItemRevisionZonaInsertDTO {
    private int idItem;
    @NotNull(message = "El id de zona es obligatorio")
    private Integer zonaIdZona;
    @NotBlank(message = "El campo descripcion es obligatorio")
    @Size(max = 80, message = "El campo descripcion no puede tener más de 80 caracteres")
    private String descripcion;
    private Integer orden;

    public ItemRevisionZonaInsertDTO() {
    }

    public int getIdItem() {
        return idItem;
    }

    public void setIdItem(int idItem) {
        this.idItem = idItem;
    }

    public Integer getZonaIdZona() {
        return zonaIdZona;
    }

    public void setZonaIdZona(Integer zonaIdZona) {
        this.zonaIdZona = zonaIdZona;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }
}
