package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotBlank;

public class ResponderPendienteDTO {

    @NotBlank(message = "La respuesta es obligatoria.")
    private String respuesta;

    public String getRespuesta() {
        return respuesta;
    }

    public void setRespuesta(String respuesta) {
        this.respuesta = respuesta;
    }
}
