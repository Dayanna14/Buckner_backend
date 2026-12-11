package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class ProductoInsertDTO {
    private int idProducto;
    @NotBlank(message = "El campo nombre es obligatorio")
    @Size(max = 60, message = "El campo nombre no puede tener más de 60 caracteres")
    private String nombre;
    @NotBlank(message = "El campo categoria es obligatorio")
    @Size(max = 30, message = "El campo categoria no puede tener más de 30 caracteres")
    private String categoria;
    @NotBlank(message = "El campo unidad es obligatorio")
    @Size(max = 10, message = "El campo unidad no puede tener más de 10 caracteres")
    private String unidad;
    @Size(max = 20, message = "El campo codigo barras no puede tener más de 20 caracteres")
    private String codigoBarras;
    @PositiveOrZero(message = "El campo stock estimado no puede ser negativo")
    private BigDecimal stockEstimado;
    @PositiveOrZero(message = "El campo consumo diario no puede ser negativo")
    private BigDecimal consumoDiario;

    public ProductoInsertDTO() {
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
