package pe.edu.upc.buckner_backend.dtos;

import java.time.LocalDate;

public class MenuMensualListDTO {
    private int idMenu;
    private LocalDate mes;
    private Long delegadaId;
    private String delegadaApodo;
    private LocalDate fechaPublicacion;
    private Boolean publicadoAutomatico;

    public MenuMensualListDTO() {
    }

    public int getIdMenu() {
        return idMenu;
    }

    public void setIdMenu(int idMenu) {
        this.idMenu = idMenu;
    }

    public LocalDate getMes() {
        return mes;
    }

    public void setMes(LocalDate mes) {
        this.mes = mes;
    }

    public Long getDelegadaId() {
        return delegadaId;
    }

    public void setDelegadaId(Long delegadaId) {
        this.delegadaId = delegadaId;
    }

    public String getDelegadaApodo() {
        return delegadaApodo;
    }

    public void setDelegadaApodo(String delegadaApodo) {
        this.delegadaApodo = delegadaApodo;
    }

    public LocalDate getFechaPublicacion() {
        return fechaPublicacion;
    }

    public void setFechaPublicacion(LocalDate fechaPublicacion) {
        this.fechaPublicacion = fechaPublicacion;
    }

    public Boolean getPublicadoAutomatico() {
        return publicadoAutomatico;
    }

    public void setPublicadoAutomatico(Boolean publicadoAutomatico) {
        this.publicadoAutomatico = publicadoAutomatico;
    }
}
