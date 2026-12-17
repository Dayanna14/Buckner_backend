package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "plato_menu")
public class PlatoMenu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPlatoMenu;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "cambiado_por_delegada", nullable = false)
    private Boolean cambiadoPorDelegada;

    @ManyToOne
    @JoinColumn(name = "id_menu", nullable = false)
    private MenuMensual menu;

    @ManyToOne
    @JoinColumn(name = "id_plato", nullable = false)
    private Plato plato;

    public PlatoMenu() {
    }

    public PlatoMenu(Long idPlatoMenu, LocalDate fecha, Boolean cambiadoPorDelegada, MenuMensual menu, Plato plato) {
        this.idPlatoMenu = idPlatoMenu;
        this.fecha = fecha;
        this.cambiadoPorDelegada = cambiadoPorDelegada;
        this.menu = menu;
        this.plato = plato;
    }

    public Long getIdPlatoMenu() {
        return idPlatoMenu;
    }

    public void setIdPlatoMenu(Long idPlatoMenu) {
        this.idPlatoMenu = idPlatoMenu;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Boolean getCambiadoPorDelegada() {
        return cambiadoPorDelegada;
    }

    public void setCambiadoPorDelegada(Boolean cambiadoPorDelegada) {
        this.cambiadoPorDelegada = cambiadoPorDelegada;
    }

    public MenuMensual getMenu() {
        return menu;
    }

    public void setMenu(MenuMensual menu) {
        this.menu = menu;
    }

    public Plato getPlato() {
        return plato;
    }

    public void setPlato(Plato plato) {
        this.plato = plato;
    }
}
