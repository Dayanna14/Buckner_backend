package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "ingrediente_plato")
public class IngredientePlato {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ingrediente")
    private int idIngrediente;

    @ManyToOne
    @JoinColumn(name = "id_plato", nullable = false)
    private Plato plato;

    @ManyToOne
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @Column(name = "cantidad_por_persona", nullable = false, precision = 10, scale = 3)
    private BigDecimal cantidadPorPersona;

    public IngredientePlato() {
    }

    public IngredientePlato(int idIngrediente, Plato plato, Producto producto, BigDecimal cantidadPorPersona) {
        this.idIngrediente = idIngrediente;
        this.plato = plato;
        this.producto = producto;
        this.cantidadPorPersona = cantidadPorPersona;
    }

    public int getIdIngrediente() {
        return idIngrediente;
    }

    public void setIdIngrediente(int idIngrediente) {
        this.idIngrediente = idIngrediente;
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

    public BigDecimal getCantidadPorPersona() {
        return cantidadPorPersona;
    }

    public void setCantidadPorPersona(BigDecimal cantidadPorPersona) {
        this.cantidadPorPersona = cantidadPorPersona;
    }
}
