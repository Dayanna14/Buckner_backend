package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "plato_menu")
public class PlatoMenu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plato_menu")
    private int idPlatoMenu;

    @ManyToOne
    @JoinColumn(name = "id_menu", nullable = false)
    private MenuMensual menu;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @ManyToOne
    @JoinColumn(name = "id_plato", nullable = false)
    private Plato plato;

    @Column(name = "cambiado_por_delegada", nullable = false)
    private Boolean cambiadoPorDelegada;

    public PlatoMenu() {
    }

    public PlatoMenu(int idPlatoMenu, MenuMensual menu, LocalDate fecha, Plato plato, Boolean cambiadoPorDelegada) {
        this.idPlatoMenu = idPlatoMenu;
        this.menu = menu;
        this.fecha = fecha;
        this.plato = plato;
        this.cambiadoPorDelegada = cambiadoPorDelegada;
    }

    public int getIdPlatoMenu() {
        return idPlatoMenu;
    }

    public void setIdPlatoMenu(int idPlatoMenu) {
        this.idPlatoMenu = idPlatoMenu;
    }

    public MenuMensual getMenu() {
        return menu;
    }

    public void setMenu(MenuMensual menu) {
        this.menu = menu;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Plato getPlato() {
        return plato;
    }

    public void setPlato(Plato plato) {
        this.plato = plato;
    }

    public Boolean getCambiadoPorDelegada() {
        return cambiadoPorDelegada;
    }

    public void setCambiadoPorDelegada(Boolean cambiadoPorDelegada) {
        this.cambiadoPorDelegada = cambiadoPorDelegada;
    }
}
