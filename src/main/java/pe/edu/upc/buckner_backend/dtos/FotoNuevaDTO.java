package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class FotoNuevaDTO {
    @NotBlank(message = "Falta la foto.")
    @Size(max = 300, message = "El enlace de la foto es demasiado largo.")
    @Pattern(regexp = "^https://[^\\s]+$", message = "El enlace de la foto no es válido.")
    private String fotoUrl;

    public String getFotoUrl() {
        return fotoUrl;
    }

    public void setFotoUrl(String fotoUrl) {
        this.fotoUrl = fotoUrl;
    }
}
