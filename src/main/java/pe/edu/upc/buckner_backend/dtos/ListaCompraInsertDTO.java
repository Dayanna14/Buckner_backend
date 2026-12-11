package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class ListaCompraInsertDTO {
    private int idLista;
    @NotBlank(message = "El campo tipo es obligatorio")
    @Size(max = 10, message = "El campo tipo no puede tener más de 10 caracteres")
    private String tipo;
    @NotNull(message = "El campo fecha es obligatorio")
    private LocalDate fecha;
    private Long usuarioId;
    @NotNull(message = "El campo cerrada es obligatorio")
    private Boolean cerrada;

    public ListaCompraInsertDTO() {
    }

    public int getIdLista() {
        return idLista;
    }

    public void setIdLista(int idLista) {
        this.idLista = idLista;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Boolean getCerrada() {
        return cerrada;
    }

    public void setCerrada(Boolean cerrada) {
        this.cerrada = cerrada;
    }
}
