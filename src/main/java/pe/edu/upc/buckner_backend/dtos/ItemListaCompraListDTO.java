package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;

public class ItemListaCompraListDTO {
    private int idItem;
    private int listaIdLista;
    private String listaTipo;
    private int productoIdProducto;
    private String productoNombre;
    private String productoUnidad;
    private BigDecimal cantidad;
    private BigDecimal precioUnitario;
    private String estado;

    public ItemListaCompraListDTO() {
    }

    public int getIdItem() {
        return idItem;
    }

    public void setIdItem(int idItem) {
        this.idItem = idItem;
    }

    public int getListaIdLista() {
        return listaIdLista;
    }

    public void setListaIdLista(int listaIdLista) {
        this.listaIdLista = listaIdLista;
    }

    public String getListaTipo() {
        return listaTipo;
    }

    public void setListaTipo(String listaTipo) {
        this.listaTipo = listaTipo;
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

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public void setCantidad(BigDecimal cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
