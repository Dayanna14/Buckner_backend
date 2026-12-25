package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public class ProductoDTO {
    private Long idProducto;

    @NotBlank(message = "El nombre del producto es obligatorio.")
    private String nombre;

    @NotBlank(message = "La categoría del producto es obligatoria.")
    private String categoria;

    @NotBlank(message = "La unidad de medida es obligatoria.")
    private String unidad;

    @NotNull(message = "El stock estimado es obligatorio.")
    @PositiveOrZero(message = "El stock no puede ser negativo.")
    private BigDecimal stockEstimado;

    @PositiveOrZero(message = "El consumo diario no puede ser negativo.")
    private BigDecimal consumoDiario;

    private String codigoBarras;

    private Boolean activo;

    @PositiveOrZero(message = "El stock mínimo no puede ser negativo.")
    private BigDecimal stockMinimo;

    @Pattern(regexp = "^(MAKRO|MERCADO|OCASION)$", message = "Elige si se compra en Makro, en el mercado o solo en una ocasión.")
    private String compra;


    public Long getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Long idProducto) {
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

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(String codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public BigDecimal getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(BigDecimal stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public String getCompra() {
        return compra;
    }

    public void setCompra(String compra) {
        this.compra = compra;
    }
}
