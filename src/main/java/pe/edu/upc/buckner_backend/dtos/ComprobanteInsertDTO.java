package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ComprobanteInsertDTO {
    private int idComprobante;
    @NotNull(message = "El id de lista es obligatorio")
    private Integer listaIdLista;
    @NotNull(message = "El id de usuario es obligatorio")
    private Long usuarioId;
    @Size(max = 10, message = "El campo serie no puede tener más de 10 caracteres")
    private String serie;
    @Size(max = 15, message = "El campo numero no puede tener más de 15 caracteres")
    private String numero;
    @NotNull(message = "El campo fecha es obligatorio")
    private LocalDate fecha;
    @PositiveOrZero(message = "El campo monto recibido no puede ser negativo")
    private BigDecimal montoRecibido;
    @NotNull(message = "El campo total es obligatorio")
    @PositiveOrZero(message = "El campo total no puede ser negativo")
    private BigDecimal total;
    @Size(max = 300, message = "El campo foto url no puede tener más de 300 caracteres")
    private String fotoUrl;
    @NotNull(message = "El campo leido por ia es obligatorio")
    private Boolean leidoPorIa;
    private Long confirmadoPorId;
    @NotNull(message = "El campo vuelto recibido es obligatorio")
    private Boolean vueltoRecibido;

    public ComprobanteInsertDTO() {
    }

    public int getIdComprobante() {
        return idComprobante;
    }

    public void setIdComprobante(int idComprobante) {
        this.idComprobante = idComprobante;
    }

    public Integer getListaIdLista() {
        return listaIdLista;
    }

    public void setListaIdLista(Integer listaIdLista) {
        this.listaIdLista = listaIdLista;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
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

    public BigDecimal getMontoRecibido() {
        return montoRecibido;
    }

    public void setMontoRecibido(BigDecimal montoRecibido) {
        this.montoRecibido = montoRecibido;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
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

    public Long getConfirmadoPorId() {
        return confirmadoPorId;
    }

    public void setConfirmadoPorId(Long confirmadoPorId) {
        this.confirmadoPorId = confirmadoPorId;
    }

    public Boolean getVueltoRecibido() {
        return vueltoRecibido;
    }

    public void setVueltoRecibido(Boolean vueltoRecibido) {
        this.vueltoRecibido = vueltoRecibido;
    }
}
