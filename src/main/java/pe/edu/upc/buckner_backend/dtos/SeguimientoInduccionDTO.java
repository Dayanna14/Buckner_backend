package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class SeguimientoInduccionDTO {

    private Long idSeguimiento;

    @NotNull(message = "La usuaria (idUsuario) es obligatorio.")
    private Long idUsuario;

    private String apodoUsuario;

    @NotNull(message = "El campo fecha es obligatorio.")
    private LocalDate fecha;

    @NotBlank(message = "El campo actividad es obligatorio.")
    private String actividad;

    private String observacion;

    private Long idRegistradoPor;

    private String apodoRegistradoPor;

    public Long getIdSeguimiento() {
        return idSeguimiento;
    }

    public void setIdSeguimiento(Long idSeguimiento) {
        this.idSeguimiento = idSeguimiento;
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

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getActividad() {
        return actividad;
    }

    public void setActividad(String actividad) {
        this.actividad = actividad;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public Long getIdRegistradoPor() {
        return idRegistradoPor;
    }

    public void setIdRegistradoPor(Long idRegistradoPor) {
        this.idRegistradoPor = idRegistradoPor;
    }

    public String getApodoRegistradoPor() {
        return apodoRegistradoPor;
    }

    public void setApodoRegistradoPor(String apodoRegistradoPor) {
        this.apodoRegistradoPor = apodoRegistradoPor;
    }
}
