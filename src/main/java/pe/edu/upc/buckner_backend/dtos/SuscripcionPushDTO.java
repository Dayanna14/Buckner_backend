package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SuscripcionPushDTO {

    @NotBlank(message = "Falta la dirección del navegador.")
    @Size(max = 700, message = "La dirección del navegador es muy larga.")
    private String endpoint;

    @NotBlank(message = "Falta la clave del navegador.")
    @Size(max = 200, message = "La clave del navegador no es válida.")
    private String p256dh;

    @NotBlank(message = "Falta la clave del navegador.")
    @Size(max = 60, message = "La clave del navegador no es válida.")
    private String auth;

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getP256dh() {
        return p256dh;
    }

    public void setP256dh(String p256dh) {
        this.p256dh = p256dh;
    }

    public String getAuth() {
        return auth;
    }

    public void setAuth(String auth) {
        this.auth = auth;
    }
}
