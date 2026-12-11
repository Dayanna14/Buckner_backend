package pe.edu.upc.buckner_backend.dtos;

import java.time.LocalDate;

public class ListaCompraListDTO {
    private int idLista;
    private String tipo;
    private LocalDate fecha;
    private Long usuarioId;
    private String usuarioApodo;
    private Boolean cerrada;

    public ListaCompraListDTO() {
    }

    public int getIdLista() {
        return idLista;
    }

    public void setIdLista(int idLista) {
        this.idLista = idLista;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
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

    public Boolean getCerrada() {
        return cerrada;
    }

    public void setCerrada(Boolean cerrada) {
        this.cerrada = cerrada;
    }
}
