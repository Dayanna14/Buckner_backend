package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;

// Lo que la app ya sabe de un renglón. Conocido y sin producto: no va a la despensa
public class ProductoReconocidoDTO {
    private Boolean conocido;
    private Long idProducto;
    private BigDecimal contenido;

    public Boolean getConocido() {
        return conocido;
    }

    public void setConocido(Boolean conocido) {
        this.conocido = conocido;
    }

    public Long getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Long idProducto) {
        this.idProducto = idProducto;
    }

    public BigDecimal getContenido() {
        return contenido;
    }

    public void setContenido(BigDecimal contenido) {
        this.contenido = contenido;
    }
}
