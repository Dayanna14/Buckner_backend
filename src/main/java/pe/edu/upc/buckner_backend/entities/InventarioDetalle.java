package pe.edu.upc.buckner_backend.entities;

import java.math.BigDecimal;

import jakarta.persistence.*;


@Entity
@Table(name = "inventario_detalle")
public class InventarioDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDetalle;

    @ManyToOne
    @JoinColumn(name = "id_inventario", nullable = false)
    private InventarioMensual inventario;

    @ManyToOne
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @Column(name = "cantidad_estimada", precision = 10, scale = 3, nullable = true)
    private BigDecimal cantidadEstimada;

    @Column(name = "cantidad_contada", precision = 10, scale = 3, nullable = false)
    private BigDecimal cantidadContada;

    @Column(name = "diferencia", precision = 10, scale = 3, nullable = false)
    private BigDecimal diferencia; // Se calcula: contada - estimada

    public InventarioDetalle() {
    }

    public Long getIdDetalle() {
        return idDetalle;
    }

    public void setIdDetalle(Long idDetalle) {
        this.idDetalle = idDetalle;
    }

    public InventarioMensual getInventario() {
        return inventario;
    }

    public void setInventario(InventarioMensual inventario) {
        this.inventario = inventario;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public BigDecimal getCantidadEstimada() {
        return cantidadEstimada;
    }

    public void setCantidadEstimada(BigDecimal cantidadEstimada) {
        this.cantidadEstimada = cantidadEstimada;
    }

    public BigDecimal getCantidadContada() {
        return cantidadContada;
    }

    public void setCantidadContada(BigDecimal cantidadContada) {
        this.cantidadContada = cantidadContada;
    }

    public BigDecimal getDiferencia() {
        return diferencia;
    }

    public void setDiferencia(BigDecimal diferencia) {
        this.diferencia = diferencia;
    }
}
