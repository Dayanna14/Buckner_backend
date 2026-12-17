package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;

public class ComprobanteDTO {
    private Long idComprobante;

    @NotNull(message = "La fecha es obligatoria.")
    private LocalDate fecha;

    @NotBlank(message = "La serie es obligatoria.")
    private String serie;

    @NotBlank(message = "El número es obligatorio.")
    private String numero;

    @NotNull(message = "El total es obligatorio.")
    @Positive(message = "El total debe ser mayor a cero.")
    private BigDecimal total;

    @PositiveOrZero(message = "El monto recibido no puede ser negativo.")
    private BigDecimal montoRecibido;

    @PositiveOrZero(message = "El vuelto recibido no puede ser negativo.")
    private BigDecimal vueltoRecibido;

    private String fotoUrl;

    @NotNull(message = "El indicador leidoPorIa es obligatorio.")
    private Boolean leidoPorIa = false;

    // Relaciones opcionales y obligatoria
    private Long idLista;

    @NotNull(message = "El id del usuario es obligatorio.")
    private Long idUsuario;

    private Long idConfirmadoPor;

    // Campos informativos al listar
    private String apodoUsuario;
    private String apodoConfirmadoPor;

    public Long getIdComprobante() {
        return idComprobante;
    }

    public void setIdComprobante(Long idComprobante) {
        this.idComprobante = idComprobante;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getSerie() {
        return serie;
    }

    public void setSerie(String serie) {
        this.serie = serie;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public BigDecimal getMontoRecibido() {
        return montoRecibido;
    }

    public void setMontoRecibido(BigDecimal montoRecibido) {
        this.montoRecibido = montoRecibido;
    }

    public BigDecimal getVueltoRecibido() {
        return vueltoRecibido;
    }

    public void setVueltoRecibido(BigDecimal vueltoRecibido) {
        this.vueltoRecibido = vueltoRecibido;
    }

    public String getFotoUrl() {
        return fotoUrl;
    }

    public void setFotoUrl(String fotoUrl) {
        this.fotoUrl = fotoUrl;
    }

    public Boolean getLeidoPorIa() {
        return leidoPorIa;
    }

    public void setLeidoPorIa(Boolean leidoPorIa) {
        this.leidoPorIa = leidoPorIa;
    }

    public Long getIdLista() {
        return idLista;
    }

    public void setIdLista(Long idLista) {
        this.idLista = idLista;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Long getIdConfirmadoPor() {
        return idConfirmadoPor;
    }

    public void setIdConfirmadoPor(Long idConfirmadoPor) {
        this.idConfirmadoPor = idConfirmadoPor;
    }

    public String getApodoUsuario() {
        return apodoUsuario;
    }

    public void setApodoUsuario(String apodoUsuario) {
        this.apodoUsuario = apodoUsuario;
    }

    public String getApodoConfirmadoPor() {
        return apodoConfirmadoPor;
    }

    public void setApodoConfirmadoPor(String apodoConfirmadoPor) {
        this.apodoConfirmadoPor = apodoConfirmadoPor;
    }
}
