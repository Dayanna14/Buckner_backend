package pe.edu.upc.buckner_backend.dtos;

import java.time.LocalDateTime;

public class HistorialAvisoDTO {

    private Long idHistorialAviso;

    private Long idAviso;

    private String accion;

    private String tituloAnterior;

    private String mensajeAnterior;

    private String tipoAnterior;

    private Boolean activoAnterior;

    private Long idUsuario;

    private String apodoUsuario;

    private LocalDateTime fecha;

    public Long getIdHistorialAviso() {
        return idHistorialAviso;
    }

    public void setIdHistorialAviso(Long idHistorialAviso) {
        this.idHistorialAviso = idHistorialAviso;
    }

    public Long getIdAviso() {
        return idAviso;
    }

    public void setIdAviso(Long idAviso) {
        this.idAviso = idAviso;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    public String getTituloAnterior() {
        return tituloAnterior;
    }

    public void setTituloAnterior(String tituloAnterior) {
        this.tituloAnterior = tituloAnterior;
    }

    public String getMensajeAnterior() {
        return mensajeAnterior;
    }

    public void setMensajeAnterior(String mensajeAnterior) {
        this.mensajeAnterior = mensajeAnterior;
    }

    public String getTipoAnterior() {
        return tipoAnterior;
    }

    public void setTipoAnterior(String tipoAnterior) {
        this.tipoAnterior = tipoAnterior;
    }

    public Boolean getActivoAnterior() {
        return activoAnterior;
    }

    public void setActivoAnterior(Boolean activoAnterior) {
        this.activoAnterior = activoAnterior;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getApodoUsuario() {
        return apodoUsuario;
    }

    public void setApodoUsuario(String apodoUsuario) {
        this.apodoUsuario = apodoUsuario;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
}
