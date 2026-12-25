package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

// Un renglón del comprobante ya confirmado por quien compró
public class CompraProductoDTO {
    @Size(max = 120, message = "El nombre de un producto es demasiado largo.")
    private String texto; // como sale en el papel; vacío si se marcó desde la lista

    @Pattern(regexp = "^[0-9]{8,14}$", message = "Un código de barras no es válido.")
    private String codigo;

    private Long idProducto; // vacío: no va a la despensa

    @Positive(message = "Las unidades deben ser más de cero.")
    @Digits(integer = 5, fraction = 3, message = "Las unidades no son válidas.")
    private BigDecimal unidades;

    @Positive(message = "La cantidad de cada producto debe ser mayor a cero.")
    @Digits(integer = 7, fraction = 3, message = "Una cantidad no es válida.")
    private BigDecimal cantidad; // en la unidad del producto

    @PositiveOrZero(message = "El precio de un producto no puede ser negativo.")
    @Digits(integer = 8, fraction = 2, message = "Un precio no es válido.")
    private BigDecimal importe;

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Long getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Long idProducto) {
        this.idProducto = idProducto;
    }

    public BigDecimal getUnidades() {
        return unidades;
    }

    public void setUnidades(BigDecimal unidades) {
        this.unidades = unidades;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public void setCantidad(BigDecimal cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public void setImporte(BigDecimal importe) {
        this.importe = importe;
    }
}
