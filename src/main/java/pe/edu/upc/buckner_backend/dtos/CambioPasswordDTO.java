package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Cambio de contraseña de la propia usuaria (passwordActual) o restablecimiento por ADMIN (solo passwordNueva)
public class CambioPasswordDTO {
    private String passwordActual;

    @NotBlank(message = "La contraseña nueva es obligatoria.")
    @Size(min = 8, max = 72, message = "La contraseña nueva debe tener entre 8 y 72 caracteres.")
    private String passwordNueva;

    public String getPasswordActual() {
        return passwordActual;
    }

    public void setPasswordActual(String passwordActual) {
        this.passwordActual = passwordActual;
    }

    public String getPasswordNueva() {
        return passwordNueva;
    }

    public void setPasswordNueva(String passwordNueva) {
        this.passwordNueva = passwordNueva;
    }
}
