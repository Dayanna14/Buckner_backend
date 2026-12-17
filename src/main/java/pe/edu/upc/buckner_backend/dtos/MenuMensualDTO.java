package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class MenuMensualDTO {
    private Long idMenu;

    @NotBlank(message = "El mes es obligatorio.")
    private String mes;

    @NotNull(message = "La fecha de publicación es obligatoria.")
    private LocalDate fechaPublicacion;

    @NotNull(message = "El indicador de publicación automática es obligatorio.")
    private Boolean publicadoAutomatico;

    @NotNull(message = "El id de la delegada es obligatorio.")
    private Long idDelegada;

    // Campo informativo al listar
    private String apodoDelegada;

    public Long getIdMenu() {
        return idMenu;
    }

    public void setIdMenu(Long idMenu) {
        this.idMenu = idMenu;
    }

    public String getMes() {
        return mes;
    }

    public void setMes(String mes) {
        this.mes = mes;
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

    public Long getIdDelegada() {
        return idDelegada;
    }

    public void setIdDelegada(Long idDelegada) {
        this.idDelegada = idDelegada;
    }

    public String getApodoDelegada() {
        return apodoDelegada;
    }

    public void setApodoDelegada(String apodoDelegada) {
        this.apodoDelegada = apodoDelegada;
    }
}
