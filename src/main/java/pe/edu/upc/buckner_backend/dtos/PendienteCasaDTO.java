package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class PendienteCasaDTO {

    private Long idPendiente;

    @NotBlank(message = "El tipo es obligatorio.")
    @Size(max = 30, message = "El tipo es muy largo.")
    private String tipo;

    @Size(max = 60, message = "El lugar admite máximo 60 caracteres.")
    private String lugar;

    @Size(max = 300, message = "El mensaje admite máximo 300 caracteres.")
    private String mensaje;

    @Size(max = 500, message = "El enlace de la foto es muy largo.")
    private String urlFoto;

    private String estado;

    private LocalDateTime fecha;

    private Long idReportadoPor;

    private String apodoReportadoPor;

    private Long idResponsable;

    private String apodoResponsable;

    private Long idResueltoPor;

    private String apodoResueltoPor;

    private LocalDateTime fechaResuelto;

    public Long getIdPendiente() {
        return idPendiente;
    }

    public void setIdPendiente(Long idPendiente) {
        this.idPendiente = idPendiente;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getUrlFoto() {
        return urlFoto;
    }

    public void setUrlFoto(String urlFoto) {
        this.urlFoto = urlFoto;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public Long getIdReportadoPor() {
        return idReportadoPor;
    }

    public void setIdReportadoPor(Long idReportadoPor) {
        this.idReportadoPor = idReportadoPor;
    }

    public String getApodoReportadoPor() {
        return apodoReportadoPor;
    }

    public void setApodoReportadoPor(String apodoReportadoPor) {
        this.apodoReportadoPor = apodoReportadoPor;
    }

    public Long getIdResponsable() {
        return idResponsable;
    }

    public void setIdResponsable(Long idResponsable) {
        this.idResponsable = idResponsable;
    }

    public String getApodoResponsable() {
        return apodoResponsable;
    }

    public void setApodoResponsable(String apodoResponsable) {
        this.apodoResponsable = apodoResponsable;
    }

    public Long getIdResueltoPor() {
        return idResueltoPor;
    }

    public void setIdResueltoPor(Long idResueltoPor) {
        this.idResueltoPor = idResueltoPor;
    }

    public String getApodoResueltoPor() {
        return apodoResueltoPor;
    }

    public void setApodoResueltoPor(String apodoResueltoPor) {
        this.apodoResueltoPor = apodoResueltoPor;
    }

    public LocalDateTime getFechaResuelto() {
        return fechaResuelto;
    }

    public void setFechaResuelto(LocalDateTime fechaResuelto) {
        this.fechaResuelto = fechaResuelto;
    }
}
