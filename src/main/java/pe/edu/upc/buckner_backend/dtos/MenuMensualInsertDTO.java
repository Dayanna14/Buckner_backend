package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class MenuMensualInsertDTO {
    private int idMenu;
    @NotNull(message = "El campo mes es obligatorio")
    private LocalDate mes;
    private Long delegadaId;
    private LocalDate fechaPublicacion;
    @NotNull(message = "El campo publicado automatico es obligatorio")
    private Boolean publicadoAutomatico;

    public MenuMensualInsertDTO() {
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
