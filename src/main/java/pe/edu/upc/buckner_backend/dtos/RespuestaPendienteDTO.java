package pe.edu.upc.buckner_backend.dtos;

import java.time.LocalDateTime;

public class RespuestaPendienteDTO {

    private Long idRespuesta;

    private Long idPendiente;

    private Long idUsuario;

    private String apodoUsuario;

    private String respuesta;

    private LocalDateTime fechaVisto;

    private LocalDateTime fechaRespuesta;

    private Integer vecesAvisada;

    public Long getIdRespuesta() {
        return idRespuesta;
    }

    public void setIdRespuesta(Long idRespuesta) {
        this.idRespuesta = idRespuesta;
    }

    public Long getIdPendiente() {
        return idPendiente;
    }

    public void setIdPendiente(Long idPendiente) {
        this.idPendiente = idPendiente;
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

    public String getRespuesta() {
        return respuesta;
    }

    public void setRespuesta(String respuesta) {
        this.respuesta = respuesta;
    }

    public LocalDateTime getFechaVisto() {
        return fechaVisto;
    }

    public void setFechaVisto(LocalDateTime fechaVisto) {
        this.fechaVisto = fechaVisto;
    }

    public LocalDateTime getFechaRespuesta() {
        return fechaRespuesta;
    }

    public void setFechaRespuesta(LocalDateTime fechaRespuesta) {
        this.fechaRespuesta = fechaRespuesta;
    }

    public Integer getVecesAvisada() {
        return vecesAvisada;
    }

    public void setVecesAvisada(Integer vecesAvisada) {
        this.vecesAvisada = vecesAvisada;
    }
}
