package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PeriodoEconomicoDTO {
    private Long idPeriodo;

    @NotNull(message = "El mes es obligatorio.")
    @Pattern(regexp = "^20[0-9]{2}-(0[1-9]|1[0-2])$", message = "El mes debe tener el formato AAAA-MM.")
    private String mes;

    @NotNull(message = "El dinero recibido es obligatorio.")
    @PositiveOrZero(message = "El dinero recibido no puede ser negativo.")
    @Digits(integer = 8, fraction = 2, message = "El dinero recibido lleva como máximo 2 decimales.")
    private BigDecimal montoRecibido;

    private LocalDate fechaRecepcion;

    @NotNull(message = "La comisión es obligatoria (puede ser 0).")
    @PositiveOrZero(message = "La comisión no puede ser negativa.")
    @Digits(integer = 8, fraction = 2, message = "La comisión lleva como máximo 2 decimales.")
    private BigDecimal comisionBancaria;

    @Positive(message = "El monto devuelto debe ser mayor a cero.")
    @Digits(integer = 8, fraction = 2, message = "El monto devuelto lleva como máximo 2 decimales.")
    private BigDecimal montoDevuelto;

    private LocalDate fechaDevolucion;

    @Size(max = 300, message = "El enlace de la constancia es demasiado largo.")
    @Pattern(regexp = "^https://.*", message = "El enlace de la constancia no es válido.")
    private String constanciaUrl;

    // Calculados: el front solo los muestra
    private String estado;
    private BigDecimal gastado;
    private Long cantidadGastos;
    private BigDecimal saldo;
    private BigDecimal porDevolver;
    private List<GrupoGastoDTO> grupos;

    public Long getIdPeriodo() {
        return idPeriodo;
    }

    public void setIdPeriodo(Long idPeriodo) {
        this.idPeriodo = idPeriodo;
    }

    public String getMes() {
        return mes;
    }

    public void setMes(String mes) {
        this.mes = mes;
    }

    public BigDecimal getMontoRecibido() {
        return montoRecibido;
    }

    public void setMontoRecibido(BigDecimal montoRecibido) {
        this.montoRecibido = montoRecibido;
    }

    public LocalDate getFechaRecepcion() {
        return fechaRecepcion;
    }

    public void setFechaRecepcion(LocalDate fechaRecepcion) {
        this.fechaRecepcion = fechaRecepcion;
    }

    public BigDecimal getComisionBancaria() {
        return comisionBancaria;
    }

    public void setComisionBancaria(BigDecimal comisionBancaria) {
        this.comisionBancaria = comisionBancaria;
    }

    public BigDecimal getMontoDevuelto() {
        return montoDevuelto;
    }

    public void setMontoDevuelto(BigDecimal montoDevuelto) {
        this.montoDevuelto = montoDevuelto;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }

    public void setFechaDevolucion(LocalDate fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public String getConstanciaUrl() {
        return constanciaUrl;
    }

    public void setConstanciaUrl(String constanciaUrl) {
        this.constanciaUrl = constanciaUrl;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public BigDecimal getGastado() {
        return gastado;
    }

    public void setGastado(BigDecimal gastado) {
        this.gastado = gastado;
    }

    public Long getCantidadGastos() {
        return cantidadGastos;
    }

    public void setCantidadGastos(Long cantidadGastos) {
        this.cantidadGastos = cantidadGastos;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public BigDecimal getPorDevolver() {
        return porDevolver;
    }

    public void setPorDevolver(BigDecimal porDevolver) {
        this.porDevolver = porDevolver;
    }

    public List<GrupoGastoDTO> getGrupos() {
        return grupos;
    }

    public void setGrupos(List<GrupoGastoDTO> grupos) {
        this.grupos = grupos;
    }
}
