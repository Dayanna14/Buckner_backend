package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

// Lo último que costó un producto, por kilo, litro o unidad
public class PrecioProductoDTO {
    private Long idProducto;
    private BigDecimal precio;
    private LocalDate fecha;
    private String tienda;

    public Long getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Long idProducto) {
        this.idProducto = idProducto;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getTienda() {
        return tienda;
    }

    public void setTienda(String tienda) {
        this.tienda = tienda;
    }
}
