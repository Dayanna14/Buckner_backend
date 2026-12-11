package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.*;

public class ZonaInsertDTO {
    private int idZona;
    @NotBlank(message = "El campo nombre es obligatorio")
    @Size(max = 40, message = "El campo nombre no puede tener más de 40 caracteres")
    private String nombre;
    @NotNull(message = "El campo activa es obligatorio")
    private Boolean activa;
    private Integer orden;

    public ZonaInsertDTO() {
    }

    public int getIdZona() {
        return idZona;
    }

    public void setIdZona(int idZona) {
        this.idZona = idZona;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Boolean getActiva() {
        return activa;
    }

    public void setActiva(Boolean activa) {
        this.activa = activa;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }
}
