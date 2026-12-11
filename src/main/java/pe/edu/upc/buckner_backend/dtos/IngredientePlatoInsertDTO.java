package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class IngredientePlatoInsertDTO {
    private int idIngrediente;
    @NotNull(message = "El id de plato es obligatorio")
    private Integer platoIdPlato;
    @NotNull(message = "El id de producto es obligatorio")
    private Integer productoIdProducto;
    @NotNull(message = "El campo cantidad por persona es obligatorio")
    @PositiveOrZero(message = "El campo cantidad por persona no puede ser negativo")
    private BigDecimal cantidadPorPersona;

    public IngredientePlatoInsertDTO() {
    }

    public int getIdIngrediente() {
        return idIngrediente;
    }

    public void setIdIngrediente(int idIngrediente) {
        this.idIngrediente = idIngrediente;
    }

    public Integer getPlatoIdPlato() {
        return platoIdPlato;
    }

    public void setPlatoIdPlato(Integer platoIdPlato) {
        this.platoIdPlato = platoIdPlato;
    }

    public Integer getProductoIdProducto() {
        return productoIdProducto;
    }

    public void setProductoIdProducto(Integer productoIdProducto) {
        this.productoIdProducto = productoIdProducto;
    }

    public BigDecimal getCantidadPorPersona() {
        return cantidadPorPersona;
    }

    public void setCantidadPorPersona(BigDecimal cantidadPorPersona) {
        this.cantidadPorPersona = cantidadPorPersona;
    }
}
