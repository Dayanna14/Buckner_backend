package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// Lo que envía el equipo técnico para aprobar o rechazar una candidata (HU-011)
public class DecisionPropuestaDTO {
    @NotNull(message = "El id de la propuesta es obligatorio.")
    private Long idPropuesta;

    @NotBlank(message = "La decisión es obligatoria: APROBADA o RECHAZADA.")
    private String estado;

    @NotBlank(message = "Indica quién del equipo técnico tomó la decisión.")
    private String decididoPor;

    private String observacion;

    public Long getIdPropuesta() {
        return idPropuesta;
    }

    public void setIdPropuesta(Long idPropuesta) {
        this.idPropuesta = idPropuesta;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getDecididoPor() {
        return decididoPor;
    }

    public void setDecididoPor(String decididoPor) {
        this.decididoPor = decididoPor;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
}
