package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;

import jakarta.validation.constraints.PositiveOrZero;

import jakarta.validation.constraints.NotNull;

public class InventarioDetalleDTO {

    private Long idDetalle;

    @NotNull(message = "El inventario mensual (idInventario) es obligatorio.")
    private Long idInventario;

    @NotNull(message = "El producto (idProducto) es obligatorio.")
    private Long idProducto;

    @PositiveOrZero(message = "La cantidad estimada no puede ser negativa.")
    private BigDecimal cantidadEstimada;

    @NotNull(message = "El campo cantidadContada es obligatorio.")
    @PositiveOrZero(message = "La cantidad contada no puede ser negativa.")
    private BigDecimal cantidadContada;

    private BigDecimal diferencia;

    public Long getIdDetalle() {
        return idDetalle;
    }

    public void setIdDetalle(Long idDetalle) {
        this.idDetalle = idDetalle;
    }

    public Long getIdInventario() {
        return idInventario;
    }

    public void setIdInventario(Long idInventario) {
        this.idInventario = idInventario;
    }

    public Long getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Long idProducto) {
        this.idProducto = idProducto;
    }

    public BigDecimal getCantidadEstimada() {
        return cantidadEstimada;
    }

    public void setCantidadEstimada(BigDecimal cantidadEstimada) {
        this.cantidadEstimada = cantidadEstimada;
    }

    public BigDecimal getCantidadContada() {
        return cantidadContada;
    }

    public void setCantidadContada(BigDecimal cantidadContada) {
        this.cantidadContada = cantidadContada;
    }

    public BigDecimal getDiferencia() {
        return diferencia;
    }

    public void setDiferencia(BigDecimal diferencia) {
        this.diferencia = diferencia;
    }
}
