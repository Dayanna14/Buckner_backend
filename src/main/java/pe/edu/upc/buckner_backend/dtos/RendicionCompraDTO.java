package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public class RendicionCompraDTO {

    private Long idRendicion;

    @NotNull(message = "La lista de compra (idLista) es obligatorio.")
    private Long idLista;

    @NotNull(message = "El campo totalRecibido es obligatorio.")
    @PositiveOrZero(message = "El campo totalRecibido no puede ser negativo.")
    private BigDecimal totalRecibido;

    @NotNull(message = "El campo totalGastado es obligatorio.")
    @PositiveOrZero(message = "El campo totalGastado no puede ser negativo.")
    private BigDecimal totalGastado;

    private BigDecimal saldoCalculado;

    private String estado;

    private Long idRevisadoPor;

    private String apodoRevisadoPor;

    private LocalDateTime fechaRevision;

    @PositiveOrZero(message = "El monto devuelto no puede ser negativo.")
    private BigDecimal montoDevuelto;

    private Long idDevolucionConfirmadaPor;

    private String apodoDevolucionConfirmadaPor;

    public Long getIdRendicion() {
        return idRendicion;
    }

    public void setIdRendicion(Long idRendicion) {
        this.idRendicion = idRendicion;
    }

    public Long getIdLista() {
        return idLista;
    }

    public void setIdLista(Long idLista) {
        this.idLista = idLista;
    }

    public BigDecimal getTotalRecibido() {
        return totalRecibido;
    }

    public void setTotalRecibido(BigDecimal totalRecibido) {
        this.totalRecibido = totalRecibido;
    }

    public BigDecimal getTotalGastado() {
        return totalGastado;
    }

    public void setTotalGastado(BigDecimal totalGastado) {
        this.totalGastado = totalGastado;
    }

    public BigDecimal getSaldoCalculado() {
        return saldoCalculado;
    }

    public void setSaldoCalculado(BigDecimal saldoCalculado) {
        this.saldoCalculado = saldoCalculado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Long getIdRevisadoPor() {
        return idRevisadoPor;
    }

    public void setIdRevisadoPor(Long idRevisadoPor) {
        this.idRevisadoPor = idRevisadoPor;
    }

    public String getApodoRevisadoPor() {
        return apodoRevisadoPor;
    }

    public void setApodoRevisadoPor(String apodoRevisadoPor) {
        this.apodoRevisadoPor = apodoRevisadoPor;
    }

    public LocalDateTime getFechaRevision() {
        return fechaRevision;
    }

    public void setFechaRevision(LocalDateTime fechaRevision) {
        this.fechaRevision = fechaRevision;
    }

    public BigDecimal getMontoDevuelto() {
        return montoDevuelto;
    }

    public void setMontoDevuelto(BigDecimal montoDevuelto) {
        this.montoDevuelto = montoDevuelto;
    }

    public Long getIdDevolucionConfirmadaPor() {
        return idDevolucionConfirmadaPor;
    }

    public void setIdDevolucionConfirmadaPor(Long idDevolucionConfirmadaPor) {
        this.idDevolucionConfirmadaPor = idDevolucionConfirmadaPor;
    }

    public String getApodoDevolucionConfirmadaPor() {
        return apodoDevolucionConfirmadaPor;
    }

    public void setApodoDevolucionConfirmadaPor(String apodoDevolucionConfirmadaPor) {
        this.apodoDevolucionConfirmadaPor = apodoDevolucionConfirmadaPor;
    }
}
