package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "producto")
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private int idProducto;

    @Column(name = "nombre", nullable = false, unique = true, length = 60)
    private String nombre;

    @Column(name = "categoria", nullable = false, length = 30)
    private String categoria;

    @Column(name = "unidad", nullable = false, length = 10)
    private String unidad;

    @Column(name = "codigo_barras", length = 20)
    private String codigoBarras;

    @Column(name = "stock_estimado", precision = 10, scale = 3)
    private BigDecimal stockEstimado;

    @Column(name = "consumo_diario", precision = 10, scale = 3)
    private BigDecimal consumoDiario;

    public Producto() {
    }

    public Producto(int idProducto, String nombre, String categoria, String unidad, String codigoBarras, BigDecimal stockEstimado, BigDecimal consumoDiario) {
        this.idProducto = idProducto;
        this.nombre = nombre;
        this.categoria = categoria;
        this.unidad = unidad;
        this.codigoBarras = codigoBarras;
        this.stockEstimado = stockEstimado;
        this.consumoDiario = consumoDiario;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getUnidad() {
        return unidad;
    }

    public void setUnidad(String unidad) {
        this.unidad = unidad;
    }

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(String codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    public BigDecimal getStockEstimado() {
        return stockEstimado;
    }

    public void setStockEstimado(BigDecimal stockEstimado) {
        this.stockEstimado = stockEstimado;
    }

    public BigDecimal getConsumoDiario() {
        return consumoDiario;
    }

    public void setConsumoDiario(BigDecimal consumoDiario) {
        this.consumoDiario = consumoDiario;
    }
}
