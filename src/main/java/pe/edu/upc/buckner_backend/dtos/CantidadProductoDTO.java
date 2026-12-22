package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;

// RF-149: cantidad consumida de un producto
public class CantidadProductoDTO {
    private String producto;
    private String unidad;
    private BigDecimal cantidad;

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

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public void setCantidad(BigDecimal cantidad) {
        this.cantidad = cantidad;
    }
}
