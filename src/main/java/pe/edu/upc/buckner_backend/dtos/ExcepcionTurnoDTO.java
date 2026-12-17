package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class ExcepcionTurnoDTO {

    private Long idExcepcion;

    @NotNull(message = "El turno (idTurno) es obligatorio.")
    private Long idTurno;

    private Long idSustituta;

    private String apodoSustituta;

    @NotBlank(message = "El campo motivo es obligatorio.")
    private String motivo;

    private String estado;

    private Long idAutorizadoPor;

    private String apodoAutorizadoPor;

    private LocalDateTime fechaRegistro;

    public Long getIdExcepcion() {
        return idExcepcion;
    }

    public void setIdExcepcion(Long idExcepcion) {
        this.idExcepcion = idExcepcion;
    }

    public Long getIdTurno() {
        return idTurno;
    }

    public void setIdTurno(Long idTurno) {
        this.idTurno = idTurno;
    }

    public Long getIdSustituta() {
        return idSustituta;
    }

    public void setIdSustituta(Long idSustituta) {
        this.idSustituta = idSustituta;
    }

    public String getApodoSustituta() {
        return apodoSustituta;
    }

    public void setApodoSustituta(String apodoSustituta) {
        this.apodoSustituta = apodoSustituta;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Long getIdAutorizadoPor() {
        return idAutorizadoPor;
    }

    public void setIdAutorizadoPor(Long idAutorizadoPor) {
        this.idAutorizadoPor = idAutorizadoPor;
    }

    public String getApodoAutorizadoPor() {
        return apodoAutorizadoPor;
    }

    public void setApodoAutorizadoPor(String apodoAutorizadoPor) {
        this.apodoAutorizadoPor = apodoAutorizadoPor;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}
