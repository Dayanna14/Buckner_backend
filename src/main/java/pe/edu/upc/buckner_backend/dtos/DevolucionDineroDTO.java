package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public class DevolucionDineroDTO {

    private Long idDevolucion;

    @NotNull(message = "La rendición de compra (idRendicion) es obligatorio.")
    private Long idRendicion;

    @NotNull(message = "El campo monto es obligatorio.")
    @PositiveOrZero(message = "El campo monto no puede ser negativo.")
    private BigDecimal monto;

    private LocalDateTime fecha;

    private Long idConfirmadoPor;

    private String apodoConfirmadoPor;

    public Long getIdDevolucion() {
        return idDevolucion;
    }

    public void setIdDevolucion(Long idDevolucion) {
        this.idDevolucion = idDevolucion;
    }

    public Long getIdRendicion() {
        return idRendicion;
    }

    public void setIdRendicion(Long idRendicion) {
        this.idRendicion = idRendicion;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public Long getIdConfirmadoPor() {
        return idConfirmadoPor;
    }

    public void setIdConfirmadoPor(Long idConfirmadoPor) {
        this.idConfirmadoPor = idConfirmadoPor;
    }

    public String getApodoConfirmadoPor() {
        return apodoConfirmadoPor;
    }

    public void setApodoConfirmadoPor(String apodoConfirmadoPor) {
        this.apodoConfirmadoPor = apodoConfirmadoPor;
    }
}
