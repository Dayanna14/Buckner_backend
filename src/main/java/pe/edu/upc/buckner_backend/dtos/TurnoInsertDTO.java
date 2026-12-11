package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class TurnoInsertDTO {
    private int idTurno;
    @NotNull(message = "El id de usuario es obligatorio")
    private Long usuarioId;
    @NotBlank(message = "El campo tipo es obligatorio")
    @Size(max = 10, message = "El campo tipo no puede tener más de 10 caracteres")
    private String tipo;
    private Integer zonaIdZona;
    @NotNull(message = "El campo fecha inicio es obligatorio")
    private LocalDate fechaInicio;
    @NotNull(message = "El campo fecha fin es obligatorio")
    private LocalDate fechaFin;
    @NotNull(message = "El campo cumplido es obligatorio")
    private Boolean cumplido;

    public TurnoInsertDTO() {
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

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Integer getZonaIdZona() {
        return zonaIdZona;
    }

    public void setZonaIdZona(Integer zonaIdZona) {
        this.zonaIdZona = zonaIdZona;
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
