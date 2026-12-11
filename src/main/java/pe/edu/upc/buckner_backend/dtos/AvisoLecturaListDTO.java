package pe.edu.upc.buckner_backend.dtos;

import java.time.LocalDateTime;

public class AvisoLecturaListDTO {
    private int idLectura;
    private int avisoIdAviso;
    private Long usuarioId;
    private String usuarioApodo;
    private LocalDateTime fecha;

    public AvisoLecturaListDTO() {
    }

    public int getIdLectura() {
        return idLectura;
    }

    public void setIdLectura(int idLectura) {
        this.idLectura = idLectura;
    }

    public int getAvisoIdAviso() {
        return avisoIdAviso;
    }

    public void setAvisoIdAviso(int avisoIdAviso) {
        this.avisoIdAviso = avisoIdAviso;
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

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
}
