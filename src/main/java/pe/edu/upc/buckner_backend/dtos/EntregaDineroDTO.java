package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.Positive;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public class EntregaDineroDTO {

    private Long idEntregaDinero;

    @NotNull(message = "La lista de compra (idLista) es obligatorio.")
    private Long idLista;

    @NotNull(message = "El campo monto es obligatorio.")
    @Positive(message = "El monto debe ser mayor a cero.")
    private BigDecimal monto;

    private LocalDateTime fecha;

    @NotNull(message = "La usuaria (idEntregadoPor) es obligatorio.")
    private Long idEntregadoPor;

    private String apodoEntregadoPor;

    @NotNull(message = "La usuaria (idRecibidoPor) es obligatorio.")
    private Long idRecibidoPor;

    private String apodoRecibidoPor;

    public Long getIdEntregaDinero() {
        return idEntregaDinero;
    }

    public void setIdEntregaDinero(Long idEntregaDinero) {
        this.idEntregaDinero = idEntregaDinero;
    }

    public Long getIdLista() {
        return idLista;
    }

    public void setIdLista(Long idLista) {
        this.idLista = idLista;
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

    public Long getIdEntregadoPor() {
        return idEntregadoPor;
    }

    public void setIdEntregadoPor(Long idEntregadoPor) {
        this.idEntregadoPor = idEntregadoPor;
    }

    public String getApodoEntregadoPor() {
        return apodoEntregadoPor;
    }

    public void setApodoEntregadoPor(String apodoEntregadoPor) {
        this.apodoEntregadoPor = apodoEntregadoPor;
    }

    public Long getIdRecibidoPor() {
        return idRecibidoPor;
    }

    public void setIdRecibidoPor(Long idRecibidoPor) {
        this.idRecibidoPor = idRecibidoPor;
    }

    public String getApodoRecibidoPor() {
        return apodoRecibidoPor;
    }

    public void setApodoRecibidoPor(String apodoRecibidoPor) {
        this.apodoRecibidoPor = apodoRecibidoPor;
    }
}
