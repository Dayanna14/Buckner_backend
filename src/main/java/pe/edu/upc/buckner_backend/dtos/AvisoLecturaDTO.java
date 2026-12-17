package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class AvisoLecturaDTO {
    private Long idLectura;

    // Si no se envía, es el momento en que la usuaria marca el aviso como leído
    private LocalDateTime fechaLectura;

    @NotNull(message = "El id del aviso es obligatorio.")
    private Long idAviso;

    @NotNull(message = "El id del usuario es obligatorio.")
    private Long idUsuario;

    // Campos informativos al listar
    private String tituloAviso;
    private String apodoUsuario;

    public Long getIdLectura() {
        return idLectura;
    }

    public void setIdLectura(Long idLectura) {
        this.idLectura = idLectura;
    }

    public LocalDateTime getFechaLectura() {
        return fechaLectura;
    }

    public void setFechaLectura(LocalDateTime fechaLectura) {
        this.fechaLectura = fechaLectura;
    }

    public Long getIdAviso() {
        return idAviso;
    }

    public void setIdAviso(Long idAviso) {
        this.idAviso = idAviso;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getTituloAviso() {
        return tituloAviso;
    }

    public void setTituloAviso(String tituloAviso) {
        this.tituloAviso = tituloAviso;
    }

    public String getApodoUsuario() {
        return apodoUsuario;
    }

    public void setApodoUsuario(String apodoUsuario) {
        this.apodoUsuario = apodoUsuario;
    }
}