package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;

import jakarta.validation.constraints.Positive;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class MovimientoInventarioDTO {

    private Long idMovimiento;

    @NotNull(message = "El producto (idProducto) es obligatorio.")
    private Long idProducto;

    @NotBlank(message = "El campo tipo es obligatorio.")
    private String tipo;

    @NotNull(message = "El campo cantidad es obligatorio.")
    @Positive(message = "La cantidad debe ser mayor a cero.")
    private BigDecimal cantidad;

    private LocalDateTime fecha;

    @NotNull(message = "La usuaria (idUsuario) es obligatorio.")
    private Long idUsuario;

    private String apodoUsuario;

    private String observacion;

    public Long getIdMovimiento() {
        return idMovimiento;
    }

    public void setIdMovimiento(Long idMovimiento) {
        this.idMovimiento = idMovimiento;
    }

    public Long getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Long idProducto) {
        this.idProducto = idProducto;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public void setCantidad(BigDecimal cantidad) {
        this.cantidad = cantidad;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getApodoUsuario() {
        return apodoUsuario;
    }

    public void setApodoUsuario(String apodoUsuario) {
        this.apodoUsuario = apodoUsuario;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
}
