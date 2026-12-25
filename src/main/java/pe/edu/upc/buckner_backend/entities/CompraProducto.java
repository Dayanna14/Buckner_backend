package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.math.BigDecimal;

// Un producto comprado: sale de los renglones del comprobante. De aquí se sabe si un precio subió o bajó
@Entity
@Table(name = "compra_producto")
public class CompraProducto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCompraProducto;

    @ManyToOne
    @JoinColumn(name = "id_comprobante", nullable = false)
    private Comprobante comprobante;

    @ManyToOne
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    // En la unidad del producto (kg, L, unidad…)
    @Column(name = "cantidad", precision = 10, scale = 3, nullable = false)
    private BigDecimal cantidad;

    // Lo pagado por todo el renglón, ya con su descuento. Vacío si el comprobante no lo dice
    @Column(name = "importe", precision = 10, scale = 2)
    private BigDecimal importe;

    // Lo que fue para las listas de aseo de las chicas y no se quedó en la despensa
    @Column(name = "repartido", precision = 10, scale = 3)
    private BigDecimal repartido;

    public CompraProducto() {
    }

    public Long getIdCompraProducto() {
        return idCompraProducto;
    }

    public void setIdCompraProducto(Long idCompraProducto) {
        this.idCompraProducto = idCompraProducto;
    }

    public Comprobante getComprobante() {
        return comprobante;
    }

    public void setComprobante(Comprobante comprobante) {
        this.comprobante = comprobante;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public void setCantidad(BigDecimal cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public void setImporte(BigDecimal importe) {
        this.importe = importe;
    }

    public BigDecimal getRepartido() {
        return repartido;
    }

    public void setRepartido(BigDecimal repartido) {
        this.repartido = repartido;
    }
}
