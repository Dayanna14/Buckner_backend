package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.Valid;
import java.util.List;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

// Lo que envía quien compró: con esto se crean juntos el comprobante y el gasto
public class RegistroGastoDTO {
    @NotNull(message = "Elige el tipo de comprobante.")
    @Pattern(regexp = "^(F|B|R|O|RHE)$", message = "El tipo de comprobante no es válido.")
    private String tipo;

    // En el recibo de Buckner y en la operación del banco no hay serie
    @Size(max = 10, message = "La serie es demasiado larga.")
    private String serie;

    @NotBlank(message = "Escribe el número del comprobante.")
    @Size(max = 30, message = "El número es demasiado largo.")
    private String numero;

    @NotNull(message = "Escribe la fecha del comprobante.")
    private LocalDate fecha;

    @NotNull(message = "Escribe el total.")
    @Positive(message = "El total debe ser mayor a cero.")
    @Digits(integer = 8, fraction = 2, message = "El total lleva como máximo 2 decimales.")
    private BigDecimal total;

    @Pattern(regexp = "^[0-9]{11}$", message = "El RUC de la tienda tiene 11 números.")
    private String rucEmisor;

    @Size(max = 150, message = "El nombre de la tienda no puede superar 150 caracteres.")
    private String razonSocial;

    @Pattern(regexp = "^[0-9]{11}$", message = "El RUC del cliente tiene 11 números.")
    private String rucCliente;

    @NotNull(message = "Elige en qué grupo va.")
    private Long idCategoria;

    @NotBlank(message = "Escribe qué compraste.")
    @Size(max = 200, message = "La descripción no puede superar 200 caracteres.")
    private String detalle;

    @NotBlank(message = "Falta la foto del comprobante.")
    @Size(max = 300, message = "El enlace de la foto es demasiado largo.")
    @Pattern(regexp = "^https://[^\\s]+$", message = "El enlace de la foto no es válido.")
    private String fotoUrl;

    private Boolean leidoPorIa = false;

    // Los productos ya confirmados. Vacío: solo se guarda el gasto
    @Valid
    @Size(max = 200, message = "Son demasiados productos para un solo comprobante.")
    private List<CompraProductoDTO> productos;

    // Si la compra es de la lista de la semana
    private Long idLista;

    @PositiveOrZero(message = "El vuelto no puede ser negativo.")
    @Digits(integer = 8, fraction = 2, message = "El vuelto lleva como máximo 2 decimales.")
    private BigDecimal vuelto;

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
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

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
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

    public String getRucCliente() {
        return rucCliente;
    }

    public void setRucCliente(String rucCliente) {
        this.rucCliente = rucCliente;
    }

    public Long getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Long idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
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

    public BigDecimal getVuelto() {
        return vuelto;
    }

    public void setVuelto(BigDecimal vuelto) {
        this.vuelto = vuelto;
    }

    public List<CompraProductoDTO> getProductos() {
        return productos;
    }

    public void setProductos(List<CompraProductoDTO> productos) {
        this.productos = productos;
    }
}
