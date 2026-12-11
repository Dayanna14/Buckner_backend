package pe.edu.upc.buckner_backend.dtos;

import java.time.LocalDate;

public class TurnoListDTO {
    private int idTurno;
    private Long usuarioId;
    private String usuarioApodo;
    private String tipo;
    private int zonaIdZona;
    private String zonaNombre;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Boolean cumplido;

    public TurnoListDTO() {
    }

    public int getIdTurno() {
        return idTurno;
    }

    public void setIdTurno(int idTurno) {
        this.idTurno = idTurno;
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

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public int getZonaIdZona() {
        return zonaIdZona;
    }

    public void setZonaIdZona(int zonaIdZona) {
        this.zonaIdZona = zonaIdZona;
    }

    public String getZonaNombre() {
        return zonaNombre;
    }

    public void setZonaNombre(String zonaNombre) {
        this.zonaNombre = zonaNombre;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public Boolean getCumplido() {
        return cumplido;
    }

    public void setCumplido(Boolean cumplido) {
        this.cumplido = cumplido;
    }
}
