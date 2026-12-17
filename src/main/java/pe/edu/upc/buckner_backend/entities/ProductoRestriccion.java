package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;


@Entity
@Table(name = "producto_restriccion")
public class ProductoRestriccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProductoRestriccion;

    @ManyToOne
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @ManyToOne
    @JoinColumn(name = "id_restriccion", nullable = false)
    private RestriccionAlimentaria restriccion;

    public ProductoRestriccion() {
    }

    public Long getIdProductoRestriccion() {
        return idProductoRestriccion;
    }

    public void setIdProductoRestriccion(Long idProductoRestriccion) {
        this.idProductoRestriccion = idProductoRestriccion;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public RestriccionAlimentaria getRestriccion() {
        return restriccion;
    }

    public void setRestriccion(RestriccionAlimentaria restriccion) {
        this.restriccion = restriccion;
    }
}
