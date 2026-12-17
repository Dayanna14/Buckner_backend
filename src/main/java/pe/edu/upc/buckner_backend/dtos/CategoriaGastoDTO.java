package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotBlank;

public class CategoriaGastoDTO {

    private Long idCategoria;

    @NotBlank(message = "El campo nombre es obligatorio.")
    private String nombre;

    private Boolean activa;

    public Long getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Long idCategoria) {
        this.idCategoria = idCategoria;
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
}
