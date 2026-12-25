package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public class CategoriaGastoDTO {

    private Long idCategoria;

    @NotBlank(message = "El campo nombre es obligatorio.")
    private String nombre;

    @Pattern(regexp = "^[0-9]{4}$", message = "El código tiene 4 números, por ejemplo 0302.")
    private String codigo;

    @Positive(message = "El orden debe ser mayor a cero.")
    private Integer orden;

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

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }
}
