package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Positive;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;
import java.math.BigDecimal;

public class GastoDTO {

    private Long idGasto;

    @NotNull(message = "El campo fecha es obligatorio.")
    private LocalDate fecha;

    @NotBlank(message = "El campo concepto es obligatorio.")
    private String concepto;

    @NotNull(message = "El campo monto es obligatorio.")
    @Positive(message = "El monto debe ser mayor a cero.")
    private BigDecimal monto;

    @NotNull(message = "La categoría de gasto (idCategoria) es obligatorio.")
    private Long idCategoria;

    @NotNull(message = "La usuaria (idRegistradoPor) es obligatorio.")
    private Long idRegistradoPor;

    private String apodoRegistradoPor;

    private String estado;

    private Long idComprobante;

    @Size(max = 300, message = "La justificación no puede superar 300 caracteres.")
    private String justificacion;

    private Long idJustificacionAutorizadaPor;

    public Long getIdGasto() {
        return idGasto;
    }

    public void setIdGasto(Long idGasto) {
        this.idGasto = idGasto;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getConcepto() {
        return concepto;
    }

    public void setConcepto(String concepto) {
        this.concepto = concepto;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public Long getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Long idCategoria) {
        this.idCategoria = idCategoria;
    }

    public Long getIdRegistradoPor() {
        return idRegistradoPor;
    }

    public void setIdRegistradoPor(Long idRegistradoPor) {
        this.idRegistradoPor = idRegistradoPor;
    }

    public String getApodoRegistradoPor() {
        return apodoRegistradoPor;
    }

    public void setApodoRegistradoPor(String apodoRegistradoPor) {
        this.apodoRegistradoPor = apodoRegistradoPor;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Long getIdComprobante() {
        return idComprobante;
    }

    public void setIdComprobante(Long idComprobante) {
        this.idComprobante = idComprobante;
    }

    public String getJustificacion() {
        return justificacion;
    }

    public void setJustificacion(String justificacion) {
        this.justificacion = justificacion;
    }

    public Long getIdJustificacionAutorizadaPor() {
        return idJustificacionAutorizadaPor;
    }

    public void setIdJustificacionAutorizadaPor(Long idJustificacionAutorizadaPor) {
        this.idJustificacionAutorizadaPor = idJustificacionAutorizadaPor;
    }
}
