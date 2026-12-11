package pe.edu.upc.buckner_backend.dtos;

import java.time.LocalDateTime;

public class AvisoListDTO {
    private int idAviso;
    private Long autorId;
    private String autorApodo;
    private String texto;
    private LocalDateTime fecha;

    public AvisoListDTO() {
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

    public String getAutorApodo() {
        return autorApodo;
    }

    public void setAutorApodo(String autorApodo) {
        this.autorApodo = autorApodo;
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
