package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.Size;

public class CumplirTurnoDTO {

    @Size(max = 1000, message = "Son demasiadas fotos.")
    private String urlEvidencia;

    @Size(max = 255, message = "El comentario admite máximo 255 caracteres.")
    private String comentario;

    public String getUrlEvidencia() {
        return urlEvidencia;
    }

    public void setUrlEvidencia(String urlEvidencia) {
        this.urlEvidencia = urlEvidencia;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    // Cocina: no se preparó lo del menú, así que no se descuenta
    private Boolean otraComida;

    public Boolean getOtraComida() {
        return otraComida;
    }

    public void setOtraComida(Boolean otraComida) {
        this.otraComida = otraComida;
    }
}
