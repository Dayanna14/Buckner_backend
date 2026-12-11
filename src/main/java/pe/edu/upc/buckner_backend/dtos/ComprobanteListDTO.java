package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ComprobanteListDTO {
    private int idComprobante;
    private int listaIdLista;
    private String listaTipo;
    private Long usuarioId;
    private String usuarioApodo;
    private String serie;
    private String numero;
    private LocalDate fecha;
    private BigDecimal montoRecibido;
    private BigDecimal total;
    private String fotoUrl;
    private Boolean leidoPorIa;
    private Long confirmadoPorId;
    private String confirmadoPorApodo;
    private Boolean vueltoRecibido;

    public ComprobanteListDTO() {
    }

    public int getIdComprobante() {
        return idComprobante;
    }

    public void setIdComprobante(int idComprobante) {
        this.idComprobante = idComprobante;
    }

    public int getListaIdLista() {
        return listaIdLista;
    }

    public void setListaIdLista(int listaIdLista) {
        this.listaIdLista = listaIdLista;
    }

    public String getListaTipo() {
        return listaTipo;
    }

    public void setListaTipo(String listaTipo) {
        this.listaTipo = listaTipo;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getUsuarioApodo() {
        return usuarioApodo;
    }

    public void setUsuarioApodo(String usuarioApodo) {
        this.usuarioApodo = usuarioApodo;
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

    public String getConfirmadoPorApodo() {
        return confirmadoPorApodo;
    }

    public void setConfirmadoPorApodo(String confirmadoPorApodo) {
        this.confirmadoPorApodo = confirmadoPorApodo;
    }

    public Boolean getVueltoRecibido() {
        return vueltoRecibido;
    }

    public void setVueltoRecibido(Boolean vueltoRecibido) {
        this.vueltoRecibido = vueltoRecibido;
    }
}
