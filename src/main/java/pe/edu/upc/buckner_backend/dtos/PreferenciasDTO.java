package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotNull;

// Preferencias que la propia usuaria cambia desde "Mi perfil"
public class PreferenciasDTO {
    @NotNull(message = "Indica si quieres recibir notificaciones en la app.")
    private Boolean aceptaNotificaciones;

    @NotNull(message = "Indica si quieres recibir correos.")
    private Boolean aceptaCorreo;

    public Boolean getAceptaNotificaciones() {
        return aceptaNotificaciones;
    }

    public void setAceptaNotificaciones(Boolean aceptaNotificaciones) {
        this.aceptaNotificaciones = aceptaNotificaciones;
    }

    public Boolean getAceptaCorreo() {
        return aceptaCorreo;
    }

    public void setAceptaCorreo(Boolean aceptaCorreo) {
        this.aceptaCorreo = aceptaCorreo;
    }
}
