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
    @JoinColumn(name = "idProducto", nullable = false)
    private Producto producto;

    // Versión de la receta a la que pertenece el ingrediente. El plato se obtiene desde la versión.
    @ManyToOne
    @JoinColumn(name = "id_version", nullable = false)
    private VersionReceta versionReceta;

    public IngredientePlato() {
    }

    public IngredientePlato(Long idIngrediente, Double cantidadPorPersona, Producto producto, VersionReceta versionReceta) {
        this.idIngrediente = idIngrediente;
        this.cantidadPorPersona = cantidadPorPersona;
        this.versionReceta = versionReceta;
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
