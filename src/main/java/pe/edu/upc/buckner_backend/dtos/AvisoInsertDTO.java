package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public class AvisoInsertDTO {
    private int idAviso;
    @NotNull(message = "El id de autor es obligatorio")
    private Long autorId;
    @NotBlank(message = "El campo texto es obligatorio")
    @Size(max = 500, message = "El campo texto no puede tener más de 500 caracteres")
    private String texto;
    @NotNull(message = "El campo fecha es obligatorio")
    private LocalDateTime fecha;

    public AvisoInsertDTO() {
    }

    public int getIdAviso() {
        return idAviso;
    }

    public void setIdAviso(int idAviso) {
        this.idAviso = idAviso;
    }

    public Long getAutorId() {
        return autorId;
    }

    public void setAutorId(Long autorId) {
        this.autorId = autorId;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
}
