package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class EntregaLimpiezaDTO {
    private Long idEntrega;

    @NotBlank(message = "La URL de evidencia es obligatoria.")
    private String urlEvidencia;

    private String comentarioUsuaria;

    private LocalDateTime fechaEntrega;

    private String estadoRevision;

    private String observacionRevision;

    private LocalDateTime fechaRevision;

    @NotNull(message = "El id del turno es obligatorio.")
    private Long idTurno;

    private Long idRevisora;

    private LocalDateTime fechaLimiteRevision;

    private LocalDateTime fechaLimiteCorreccion;

    private String tipoAceptacion;

    private String motivoExcepcion;

    private Integer intento;

    private String decisionAdmin; // solo informativo: la pone el servidor


    public String getDecisionAdmin() {
        return decisionAdmin;
    }

    public void setDecisionAdmin(String decisionAdmin) {
        this.decisionAdmin = decisionAdmin;
    }

    public Long getIdEntrega() {
        return idEntrega;
    }

    public void setIdEntrega(Long idEntrega) {
        this.idEntrega = idEntrega;
    }

    public String getUrlEvidencia() {
        return urlEvidencia;
    }

    public void setUrlEvidencia(String urlEvidencia) {
        this.urlEvidencia = urlEvidencia;
    }

    public String getComentarioUsuaria() {
        return comentarioUsuaria;
    }

    public void setComentarioUsuaria(String comentarioUsuaria) {
        this.comentarioUsuaria = comentarioUsuaria;
    }

    public LocalDateTime getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(LocalDateTime fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public String getEstadoRevision() {
        return estadoRevision;
    }

    public void setEstadoRevision(String estadoRevision) {
        this.estadoRevision = estadoRevision;
    }

    public String getObservacionRevision() {
        return observacionRevision;
    }

    public void setObservacionRevision(String observacionRevision) {
        this.observacionRevision = observacionRevision;
    }

    public LocalDateTime getFechaRevision() {
        return fechaRevision;
    }

    public void setFechaRevision(LocalDateTime fechaRevision) {
        this.fechaRevision = fechaRevision;
    }

    public Long getIdTurno() {
        return idTurno;
    }

    public void setIdTurno(Long idTurno) {
        this.idTurno = idTurno;
    }

    public Long getIdRevisora() {
        return idRevisora;
    }

    public void setIdRevisora(Long idRevisora) {
        this.idRevisora = idRevisora;
    }

    public LocalDateTime getFechaLimiteRevision() {
        return fechaLimiteRevision;
    }

    public void setFechaLimiteRevision(LocalDateTime fechaLimiteRevision) {
        this.fechaLimiteRevision = fechaLimiteRevision;
    }

    public LocalDateTime getFechaLimiteCorreccion() {
        return fechaLimiteCorreccion;
    }

    public void setFechaLimiteCorreccion(LocalDateTime fechaLimiteCorreccion) {
        this.fechaLimiteCorreccion = fechaLimiteCorreccion;
    }

    public String getTipoAceptacion() {
        return tipoAceptacion;
    }

    public void setTipoAceptacion(String tipoAceptacion) {
        this.tipoAceptacion = tipoAceptacion;
    }

    public String getMotivoExcepcion() {
        return motivoExcepcion;
    }

    public void setMotivoExcepcion(String motivoExcepcion) {
        this.motivoExcepcion = motivoExcepcion;
    }

    public Integer getIntento() {
        return intento;
    }

    public void setIntento(Integer intento) {
        this.intento = intento;
    }
}
