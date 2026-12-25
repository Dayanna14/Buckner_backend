package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;

// RN-64 a RN-67 / HU-050 y HU-051: cálculo de un producto de la lista de compras
public class CalculoCompraDTO {
    private Long idProducto;
    private String producto;
    private String unidad;
    private BigDecimal cantidadNecesaria;
    private BigDecimal existenciaConfirmada;
    private BigDecimal cantidadPorComprar;
    private Boolean verificado;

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

    public BigDecimal getCantidadNecesaria() {
        return cantidadNecesaria;
    }

    public void setCantidadNecesaria(BigDecimal cantidadNecesaria) {
        this.cantidadNecesaria = cantidadNecesaria;
    }

    public BigDecimal getExistenciaConfirmada() {
        return existenciaConfirmada;
    }

    public void setExistenciaConfirmada(BigDecimal existenciaConfirmada) {
        this.existenciaConfirmada = existenciaConfirmada;
    }

    public BigDecimal getCantidadPorComprar() {
        return cantidadPorComprar;
    }

    public void setCantidadPorComprar(BigDecimal cantidadPorComprar) {
        this.cantidadPorComprar = cantidadPorComprar;
    }

    public Boolean getVerificado() {
        return verificado;
    }

    public void setVerificado(Boolean verificado) {
        this.verificado = verificado;
    }

    private String compra; // MAKRO, MERCADO u OCASION

    public String getCompra() {
        return compra;
    }

    public void setCompra(String compra) {
        this.compra = compra;
    }
}
