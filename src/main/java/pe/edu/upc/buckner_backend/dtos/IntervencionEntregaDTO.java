package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// HU-031: decisión del equipo técnico sobre una entrega rechazada
public class IntervencionEntregaDTO {

    @NotNull(message = "La entrega (idEntrega) es obligatoria.")
    private Long idEntrega;

    @NotBlank(message = "La decisión es obligatoria: ACEPTAR, NUEVA_CORRECCION o MANTENER_RECHAZO.")
    private String decision;

    @NotBlank(message = "La observación del equipo técnico es obligatoria.")
    private String observacion;

    // RN-51: un retraso justificado puede tener un plazo de 10 a 15 días
    @Min(value = 1, message = "Los días adicionales deben ser al menos 1.")
    @Max(value = 15, message = "Los días adicionales no pueden ser más de 15.")
    private Integer diasAdicionales;

    public Long getIdEntrega() {
        return idEntrega;
    }

    public void setIdEntrega(Long idEntrega) {
        this.idEntrega = idEntrega;
    }

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public Integer getDiasAdicionales() {
        return diasAdicionales;
    }

    public void setDiasAdicionales(Integer diasAdicionales) {
        this.diasAdicionales = diasAdicionales;
    }
}
