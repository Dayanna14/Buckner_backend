package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class IngredientePlatoDTO {
    private Long idIngrediente;

    @NotNull(message = "La cantidad por persona es obligatoria.")
    @Positive(message = "La cantidad debe ser mayor a cero.")
    private Double cantidadPorPersona;

    @NotNull(message = "El id del plato es obligatorio.")
    private Long idPlato;

    @NotNull(message = "El id del producto es obligatorio.")
    private Long idProducto;

    // Campos informativos opcionales al listar
    private String nombreProducto;
    private String unidadProducto;

    public Long getIdIngrediente() {
        return idIngrediente;
    }

    public void setIdIngrediente(Long idIngrediente) {
        this.idIngrediente = idIngrediente;
    }

    public Double getCantidadPorPersona() {
        return cantidadPorPersona;
    }

    public void setCantidadPorPersona(Double cantidadPorPersona) {
        this.cantidadPorPersona = cantidadPorPersona;
    }

    public Long getIdPlato() {
        return idPlato;
    }

    public void setIdPlato(Long idPlato) {
        this.idPlato = idPlato;
    }

    public Long getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Long idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public String getUnidadProducto() {
        return unidadProducto;
    }

    public void setUnidadProducto(String unidadProducto) {
        this.unidadProducto = unidadProducto;
    }
}
