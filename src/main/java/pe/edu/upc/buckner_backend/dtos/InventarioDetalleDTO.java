package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.PositiveOrZero;

import jakarta.validation.constraints.NotNull;

public class InventarioDetalleDTO {

    private Long idDetalle;

    @NotNull(message = "El inventario mensual (idInventario) es obligatorio.")
    private Long idInventario;

    @NotNull(message = "El producto (idProducto) es obligatorio.")
    private Long idProducto;

    @PositiveOrZero(message = "La cantidad estimada no puede ser negativa.")
    private Double cantidadEstimada;

    @NotNull(message = "El campo cantidadContada es obligatorio.")
    @PositiveOrZero(message = "La cantidad contada no puede ser negativa.")
    private Double cantidadContada;

    private Double diferencia;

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

    public Double getCantidadEstimada() {
        return cantidadEstimada;
    }

    public void setCantidadEstimada(Double cantidadEstimada) {
        this.cantidadEstimada = cantidadEstimada;
    }

    public Double getCantidadContada() {
        return cantidadContada;
    }

    public void setCantidadContada(Double cantidadContada) {
        this.cantidadContada = cantidadContada;
    }

    public Double getDiferencia() {
        return diferencia;
    }

    public void setDiferencia(Double diferencia) {
        this.diferencia = diferencia;
    }
}
