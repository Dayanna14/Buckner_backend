package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;

// RF-148: producto con existencias insuficientes
public class ReposicionDTO {
    private Long idProducto;
    private String producto;
    private String unidad;
    private BigDecimal stockEstimado;
    private BigDecimal stockMinimo;

    public Long getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Long idProducto) {
        this.idProducto = idProducto;
    }

    public String getProducto() {
        return producto;
    }

    public void setProducto(String producto) {
        this.producto = producto;
    }

    public String getUnidad() {
        return unidad;
    }

    public void setUnidad(String unidad) {
        this.unidad = unidad;
    }

    public BigDecimal getStockEstimado() {
        return stockEstimado;
    }

    public void setStockEstimado(BigDecimal stockEstimado) {
        this.stockEstimado = stockEstimado;
    }

    public BigDecimal getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(BigDecimal stockMinimo) {
        this.stockMinimo = stockMinimo;
    }
}
