package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.math.BigDecimal;

// Lo que la app aprende: cómo llama la tienda a un producto («AVN X 2KG» es Avena y trae 2 kg).
// Sin producto significa que eso no va a la despensa.
@Entity
@Table(name = "nombre_producto")
public class NombreProducto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idNombre;

    // Código de barras; si no hay, el nombre como sale en el papel
    @Column(name = "clave", length = 80, nullable = false, unique = true)
    private String clave;

    @ManyToOne
    @JoinColumn(name = "id_producto")
    private Producto producto;

    // Cuánto trae cada unidad comprada, en la unidad del producto
    @Column(name = "contenido", precision = 10, scale = 3)
    private BigDecimal contenido;

    public NombreProducto() {
    }

    public Long getIdNombre() {
        return idNombre;
    }

    public void setIdNombre(Long idNombre) {
        this.idNombre = idNombre;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public BigDecimal getContenido() {
        return contenido;
    }

    public void setContenido(BigDecimal contenido) {
        this.contenido = contenido;
    }
}
