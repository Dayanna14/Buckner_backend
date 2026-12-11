package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class PlatoMenuInsertDTO {
    private int idPlatoMenu;
    @NotNull(message = "El id de menu es obligatorio")
    private Integer menuIdMenu;
    @NotNull(message = "El campo fecha es obligatorio")
    private LocalDate fecha;
    @NotNull(message = "El id de plato es obligatorio")
    private Integer platoIdPlato;
    @NotNull(message = "El campo cambiado por delegada es obligatorio")
    private Boolean cambiadoPorDelegada;

    public PlatoMenuInsertDTO() {
    }

    public int getIdPlatoMenu() {
        return idPlatoMenu;
    }

    public void setIdPlatoMenu(int idPlatoMenu) {
        this.idPlatoMenu = idPlatoMenu;
    }

    public Integer getMenuIdMenu() {
        return menuIdMenu;
    }

    public void setMenuIdMenu(Integer menuIdMenu) {
        this.menuIdMenu = menuIdMenu;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Integer getPlatoIdPlato() {
        return platoIdPlato;
    }

    public void setPlatoIdPlato(Integer platoIdPlato) {
        this.platoIdPlato = platoIdPlato;
    }

    public Boolean getCambiadoPorDelegada() {
        return cambiadoPorDelegada;
    }

    public void setCambiadoPorDelegada(Boolean cambiadoPorDelegada) {
        this.cambiadoPorDelegada = cambiadoPorDelegada;
    }
}
