package pe.edu.upc.buckner_backend.entities;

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

    @Column(name = "cantidad_estimada", nullable = true)
    private Double cantidadEstimada;

    @Column(name = "cantidad_contada", nullable = false)
    private Double cantidadContada;

    @Column(name = "diferencia", nullable = false)
    private Double diferencia; // Se calcula: contada - estimada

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

    public Double getCantidadEstimada() {
        return cantidadEstimada;
    }

    public void setCantidadEstimada(Double cantidadEstimada) {
        this.cantidadEstimada = cantidadEstimada;
    }

    public Double getCantidadContada() {
        return cantidadContada;
    }

    public void setCantidadContada(Double cantidadContada) {
        this.cantidadContada = cantidadContada;
    }

    public Double getDiferencia() {
        return diferencia;
    }

    public void setDiferencia(Double diferencia) {
        this.diferencia = diferencia;
    }
}
