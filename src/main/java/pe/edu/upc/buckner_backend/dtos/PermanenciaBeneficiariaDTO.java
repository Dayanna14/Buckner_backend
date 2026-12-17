package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class PermanenciaBeneficiariaDTO {

    private Long idPermanencia;

    @NotNull(message = "La usuaria (idUsuario) es obligatorio.")
    private Long idUsuario;

    private String apodoUsuario;

    @NotNull(message = "El campo fechaIngreso es obligatorio.")
    private LocalDate fechaIngreso;

    private LocalDate fechaEgreso;

    private String estado;

    private String motivo;

    public Long getIdPermanencia() {
        return idPermanencia;
    }

    public void setIdPermanencia(Long idPermanencia) {
        this.idPermanencia = idPermanencia;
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

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public LocalDate getFechaEgreso() {
        return fechaEgreso;
    }

    public void setFechaEgreso(LocalDate fechaEgreso) {
        this.fechaEgreso = fechaEgreso;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}
