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
    private MenuSemanal menu;

    // Versión exacta de la receta usada en este menú. El plato se obtiene desde la versión.
    @ManyToOne
    @JoinColumn(name = "id_version", nullable = false)
    private VersionReceta versionReceta;

    public PlatoMenu() {
    }

    public PlatoMenu(Long idPlatoMenu, LocalDate fecha, Boolean cambiadoPorDelegada, MenuSemanal menu, VersionReceta versionReceta) {
        this.idPlatoMenu = idPlatoMenu;
        this.fecha = fecha;
        this.cambiadoPorDelegada = cambiadoPorDelegada;
        this.menu = menu;
        this.versionReceta = versionReceta;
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

    public MenuSemanal getMenu() {
        return menu;
    }

    public void setMenu(MenuSemanal menu) {
        this.menu = menu;
    }

    public VersionReceta getVersionReceta() {
        return versionReceta;
    }

    public void setVersionReceta(VersionReceta versionReceta) {
        this.versionReceta = versionReceta;
    }
}
