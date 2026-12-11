package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class ItemListaCompraInsertDTO {
    private int idItem;
    @NotNull(message = "El id de lista es obligatorio")
    private Integer listaIdLista;
    @NotNull(message = "El id de producto es obligatorio")
    private Integer productoIdProducto;
    @NotNull(message = "El campo cantidad es obligatorio")
    @PositiveOrZero(message = "El campo cantidad no puede ser negativo")
    private BigDecimal cantidad;
    @PositiveOrZero(message = "El campo precio unitario no puede ser negativo")
    private BigDecimal precioUnitario;
    @NotBlank(message = "El campo estado es obligatorio")
    @Size(max = 15, message = "El campo estado no puede tener más de 15 caracteres")
    private String estado;

    public ItemListaCompraInsertDTO() {
    }

    public int getIdItem() {
        return idItem;
    }

    public void setIdItem(int idItem) {
        this.idItem = idItem;
    }

    public Integer getListaIdLista() {
        return listaIdLista;
    }

    public void setListaIdLista(Integer listaIdLista) {
        this.listaIdLista = listaIdLista;
    }

    public Integer getProductoIdProducto() {
        return productoIdProducto;
    }

    public void setProductoIdProducto(Integer productoIdProducto) {
        this.productoIdProducto = productoIdProducto;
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
