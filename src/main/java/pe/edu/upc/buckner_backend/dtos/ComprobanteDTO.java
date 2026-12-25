package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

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

    @Pattern(regexp = "^(F|B|R|O|RHE)$", message = "El tipo de comprobante no es válido.")
    private String tipo;

    @Pattern(regexp = "^[0-9]{11}$", message = "El RUC del cliente tiene 11 números.")
    private String rucCliente;

    // La tienda: con el RUC del emisor el sistema la busca o la crea
    private Long idProveedor;

    private String rucEmisor;

    @Size(max = 150, message = "El nombre de la tienda no puede superar 150 caracteres.")
    private String razonSocial;

    @Size(max = 150, message = "El nombre de quien vendió no puede superar 150 caracteres.")
    private String emisorNombre;

    // Solo los cambia la administración (o quien sube la foto nueva) con sus propias rutas
    private Boolean fotoObservada;
    private Boolean nombreRevisado;
    private Boolean anulado;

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

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getRucCliente() {
        return rucCliente;
    }

    public void setRucCliente(String rucCliente) {
        this.rucCliente = rucCliente;
    }

    public String getEmisorNombre() {
        return emisorNombre;
    }

    public void setEmisorNombre(String emisorNombre) {
        this.emisorNombre = emisorNombre;
    }

    public Long getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(Long idProveedor) {
        this.idProveedor = idProveedor;
    }

    public String getRucEmisor() {
        return rucEmisor;
    }

    public void setRucEmisor(String rucEmisor) {
        this.rucEmisor = rucEmisor;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public Boolean getNombreRevisado() {
        return nombreRevisado;
    }

    public void setNombreRevisado(Boolean nombreRevisado) {
        this.nombreRevisado = nombreRevisado;
    }

    public Boolean getFotoObservada() {
        return fotoObservada;
    }

    public void setFotoObservada(Boolean fotoObservada) {
        this.fotoObservada = fotoObservada;
    }

    public Boolean getAnulado() {
        return anulado;
    }

    public void setAnulado(Boolean anulado) {
        this.anulado = anulado;
    }
}
