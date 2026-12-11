package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;

public class IngredientePlatoListDTO {
    private int idIngrediente;
    private int platoIdPlato;
    private String platoNombre;
    private int productoIdProducto;
    private String productoNombre;
    private String productoUnidad;
    private BigDecimal cantidadPorPersona;

    public IngredientePlatoListDTO() {
    }

    public int getIdIngrediente() {
        return idIngrediente;
    }

    public void setIdIngrediente(int idIngrediente) {
        this.idIngrediente = idIngrediente;
    }

    public int getPlatoIdPlato() {
        return platoIdPlato;
    }

    public void setPlatoIdPlato(int platoIdPlato) {
        this.platoIdPlato = platoIdPlato;
    }

    public String getPlatoNombre() {
        return platoNombre;
    }

    public void setPlatoNombre(String platoNombre) {
        this.platoNombre = platoNombre;
    }

    public int getProductoIdProducto() {
        return productoIdProducto;
    }

    public void setProductoIdProducto(int productoIdProducto) {
        this.productoIdProducto = productoIdProducto;
    }

    public String getProductoNombre() {
        return productoNombre;
    }

    public void setProductoNombre(String productoNombre) {
        this.productoNombre = productoNombre;
    }

    public String getProductoUnidad() {
        return productoUnidad;
    }

    public void setProductoUnidad(String productoUnidad) {
        this.productoUnidad = productoUnidad;
    }

    public BigDecimal getCantidadPorPersona() {
        return cantidadPorPersona;
    }

    public void setCantidadPorPersona(BigDecimal cantidadPorPersona) {
        this.cantidadPorPersona = cantidadPorPersona;
    }
}
