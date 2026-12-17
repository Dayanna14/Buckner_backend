package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;


@Entity
@Table(name = "ingrediente_plato", uniqueConstraints = @UniqueConstraint(columnNames = {"id_version", "idProducto"}))
public class IngredientePlato {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idIngrediente;

    @Column(name = "cantidadPorPersona", nullable = false)
    private Double cantidadPorPersona;

    @ManyToOne
    @JoinColumn(name = "idPlato", nullable = false)
    private Plato plato;

    @ManyToOne
    @JoinColumn(name = "idProducto", nullable = false)
    private Producto producto;

    // Versión de la receta a la que pertenece el ingrediente (historial de recetas)
    @ManyToOne
    @JoinColumn(name = "id_version")
    private VersionReceta versionReceta;

    public IngredientePlato() {
    }

    public IngredientePlato(Long idIngrediente, Double cantidadPorPersona, Plato plato, Producto producto) {
        this.idIngrediente = idIngrediente;
        this.cantidadPorPersona = cantidadPorPersona;
        this.plato = plato;
        this.producto = producto;
    }

    public Long getIdIngrediente() {
        return idIngrediente;
    }

    public void setIdIngrediente(Long idIngrediente) {
        this.idIngrediente = idIngrediente;
    }

    public Double getCantidadPorPersona() {
        return cantidadPorPersona;
    }

    public void setCantidadPorPersona(Double cantidadPorPersona) {
        this.cantidadPorPersona = cantidadPorPersona;
    }

    public Plato getPlato() {
        return plato;
    }

    public void setPlato(Plato plato) {
        this.plato = plato;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public VersionReceta getVersionReceta() {
        return versionReceta;
    }

    public void setVersionReceta(VersionReceta versionReceta) {
        this.versionReceta = versionReceta;
    }
}
