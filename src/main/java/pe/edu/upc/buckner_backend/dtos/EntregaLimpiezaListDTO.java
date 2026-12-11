package pe.edu.upc.buckner_backend.dtos;

import java.time.LocalDateTime;

public class EntregaLimpiezaListDTO {
    private int idEntrega;
    private int turnoIdTurno;
    private String turnoTipo;
    private Long receptoraId;
    private String receptoraApodo;
    private Integer intento;
    private String estado;
    private String fotoUrl;
    private LocalDateTime fecha;
    private LocalDateTime fechaRevision;
    private String comentario;
    private Long adminResolvioId;
    private String adminResolvioApodo;

    public EntregaLimpiezaListDTO() {
    }

    public int getIdEntrega() {
        return idEntrega;
    }

    public void setIdEntrega(int idEntrega) {
        this.idEntrega = idEntrega;
    }

    public int getTurnoIdTurno() {
        return turnoIdTurno;
    }

    public void setTurnoIdTurno(int turnoIdTurno) {
        this.turnoIdTurno = turnoIdTurno;
    }

    public String getTurnoTipo() {
        return turnoTipo;
    }

    public void setTurnoTipo(String turnoTipo) {
        this.turnoTipo = turnoTipo;
    }

    public Long getReceptoraId() {
        return receptoraId;
    }

    public void setReceptoraId(Long receptoraId) {
        this.receptoraId = receptoraId;
    }

    public String getReceptoraApodo() {
        return receptoraApodo;
    }

    public void setReceptoraApodo(String receptoraApodo) {
        this.receptoraApodo = receptoraApodo;
    }

    public Integer getIntento() {
        return intento;
    }

    public void setIntento(Integer intento) {
        this.intento = intento;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getFotoUrl() {
        return fotoUrl;
    }

    public void setFotoUrl(String fotoUrl) {
        this.fotoUrl = fotoUrl;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public LocalDateTime getFechaRevision() {
        return fechaRevision;
    }

    public void setFechaRevision(LocalDateTime fechaRevision) {
        this.fechaRevision = fechaRevision;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public Long getAdminResolvioId() {
        return adminResolvioId;
    }

    public void setAdminResolvioId(Long adminResolvioId) {
        this.adminResolvioId = adminResolvioId;
    }

    public String getAdminResolvioApodo() {
        return adminResolvioApodo;
    }

    public void setAdminResolvioApodo(String adminResolvioApodo) {
        this.adminResolvioApodo = adminResolvioApodo;
    }
}
