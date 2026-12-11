package pe.edu.upc.buckner_backend.dtos;

import java.time.LocalDate;

public class PlatoMenuListDTO {
    private int idPlatoMenu;
    private int menuIdMenu;
    private LocalDate menuMes;
    private LocalDate fecha;
    private int platoIdPlato;
    private String platoNombre;
    private Boolean cambiadoPorDelegada;

    public PlatoMenuListDTO() {
    }

    public int getIdPlatoMenu() {
        return idPlatoMenu;
    }

    public void setIdPlatoMenu(int idPlatoMenu) {
        this.idPlatoMenu = idPlatoMenu;
    }

    public int getMenuIdMenu() {
        return menuIdMenu;
    }

    public void setMenuIdMenu(int menuIdMenu) {
        this.menuIdMenu = menuIdMenu;
    }

    public LocalDate getMenuMes() {
        return menuMes;
    }

    public void setMenuMes(LocalDate menuMes) {
        this.menuMes = menuMes;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public int getPlatoIdPlato() {
        return platoIdPlato;
    }

    public void setPlatoIdPlato(int platoIdPlato) {
        this.platoIdPlato = platoIdPlato;
    }

    public String getPlatoNombre() {
        return platoNombre;
    }

    public void setPlatoNombre(String platoNombre) {
        this.platoNombre = platoNombre;
    }

    public Boolean getCambiadoPorDelegada() {
        return cambiadoPorDelegada;
    }

    public void setCambiadoPorDelegada(Boolean cambiadoPorDelegada) {
        this.cambiadoPorDelegada = cambiadoPorDelegada;
    }
}
