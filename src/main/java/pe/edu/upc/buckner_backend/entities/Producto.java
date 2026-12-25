package pe.edu.upc.buckner_backend.entities;

import java.math.BigDecimal;

import jakarta.persistence.*;


@Entity
@Table(name = "producto")
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProducto;

    @Column(name = "nombre", length = 100, nullable = false, unique = true)
    private String nombre;

    @Column(name = "categoria", length = 50, nullable = false)
    private String categoria;

    @Column(name = "unidad", length = 20, nullable = false)
    private String unidad;

    @Column(name = "stockEstimado", precision = 10, scale = 3, nullable = false)
    private BigDecimal stockEstimado;

    @Column(name = "consumoDiario", precision = 10, scale = 3)
    private BigDecimal consumoDiario;

    @Column(name = "codigoBarras", length = 50)
    private String codigoBarras;

    @Column(name = "activo")
    private Boolean activo; // Disponibilidad del producto

    @Column(name = "stock_minimo", precision = 10, scale = 3)
    private BigDecimal stockMinimo; // Umbral de reposición


    // Dónde se compra: MAKRO (una vez al mes), MERCADO (cada semana) u OCASION (solo para celebraciones)
    @Column(name = "compra", length = 10)
    private String compra;

    public Producto() {
    }

    public Producto(Long idProducto, String nombre, String categoria, String unidad, BigDecimal stockEstimado, BigDecimal consumoDiario, String codigoBarras) {
        this.idProducto = idProducto;
        this.nombre = nombre;
        this.categoria = categoria;
        this.unidad = unidad;
        this.stockEstimado = stockEstimado;
        this.consumoDiario = consumoDiario;
        this.codigoBarras = codigoBarras;
    }

    public Long getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Long idProducto) {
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

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(String codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public BigDecimal getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(BigDecimal stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public String getCompra() {
        return lugar(compra, categoria);
    }

    public void setCompra(String compra) {
        this.compra = compra;
    }

    // Si nadie lo eligió: lo fresco es del mercado y lo demás de Makro
    public static String lugar(String compra, String categoria) {
        if (compra != null) {
            return compra;
        }
        return categoria != null && java.util.List.of("Verduras", "Frutas", "Carnes", "Panadería", "Otros").contains(categoria) ? "MERCADO" : "MAKRO";
    }
}
