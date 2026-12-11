package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public class AvisoLecturaInsertDTO {
    private int idLectura;
    @NotNull(message = "El id de aviso es obligatorio")
    private Integer avisoIdAviso;
    @NotNull(message = "El id de usuario es obligatorio")
    private Long usuarioId;
    @NotNull(message = "El campo fecha es obligatorio")
    private LocalDateTime fecha;

    public AvisoLecturaInsertDTO() {
    }

    public int getIdLectura() {
        return idLectura;
    }

    public void setIdLectura(int idLectura) {
        this.idLectura = idLectura;
    }

    public Integer getAvisoIdAviso() {
        return avisoIdAviso;
    }

    public void setAvisoIdAviso(Integer avisoIdAviso) {
        this.avisoIdAviso = avisoIdAviso;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
}
