package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotNull;

public class ProductoRestriccionDTO {

    private Long idProductoRestriccion;

    @NotNull(message = "El producto (idProducto) es obligatorio.")
    private Long idProducto;

    @NotNull(message = "La restricción alimentaria (idRestriccion) es obligatorio.")
    private Long idRestriccion;

    public Long getIdProductoRestriccion() {
        return idProductoRestriccion;
    }

    public void setIdProductoRestriccion(Long idProductoRestriccion) {
        this.idProductoRestriccion = idProductoRestriccion;
    }

    public Long getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Long idProducto) {
        this.idProducto = idProducto;
    }

    public Long getIdRestriccion() {
        return idRestriccion;
    }

    public void setIdRestriccion(Long idRestriccion) {
        this.idRestriccion = idRestriccion;
    }
}
