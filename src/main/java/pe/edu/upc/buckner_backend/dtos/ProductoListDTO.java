package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;

public class ProductoListDTO {
    private int idProducto;
    private String nombre;
    private String categoria;
    private String unidad;
    private String codigoBarras;
    private BigDecimal stockEstimado;
    private BigDecimal consumoDiario;

    public ProductoListDTO() {
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getUnidad() {
        return unidad;
    }

    public void setUnidad(String unidad) {
        this.unidad = unidad;
    }

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(String codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    public BigDecimal getStockEstimado() {
        return stockEstimado;
    }

    public void setStockEstimado(BigDecimal stockEstimado) {
        this.stockEstimado = stockEstimado;
    }

    public BigDecimal getConsumoDiario() {
        return consumoDiario;
    }

    public void setConsumoDiario(BigDecimal consumoDiario) {
        this.consumoDiario = consumoDiario;
    }
}
