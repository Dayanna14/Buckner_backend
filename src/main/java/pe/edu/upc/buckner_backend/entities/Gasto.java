package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.math.BigDecimal;

@Entity
@Table(name = "gasto")
public class Gasto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idGasto;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "concepto", length = 200, nullable = false)
    private String concepto;

    @Column(name = "monto", precision = 10, scale = 2, nullable = false)
    private BigDecimal monto;

    @ManyToOne
    @JoinColumn(name = "id_categoria", nullable = false)
    private CategoriaGasto categoria;

    @ManyToOne
    @JoinColumn(name = "id_registrado_por", nullable = false)
    private Users registradoPor;

    @Column(name = "estado", length = 20, nullable = false)
    private String estado; // REGISTRADO, CORREGIDO, ANULADO

    @ManyToOne
    @JoinColumn(name = "id_comprobante", nullable = true)
    private Comprobante comprobante;

    // Si el gasto no tiene comprobante, se explica aquí y una responsable lo autoriza
    @Column(name = "justificacion", length = 300)
    private String justificacion;

    @ManyToOne
    @JoinColumn(name = "id_justificacion_autorizada_por", nullable = true)
    private Users justificacionAutorizadaPor;

    public Gasto() {
    }

    public Long getIdGasto() {
        return idGasto;
    }

    public void setIdGasto(Long idGasto) {
        this.idGasto = idGasto;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getConcepto() {
        return concepto;
    }

    public void setConcepto(String concepto) {
        this.concepto = concepto;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public CategoriaGasto getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaGasto categoria) {
        this.categoria = categoria;
    }

    public Users getRegistradoPor() {
        return registradoPor;
    }

    public void setRegistradoPor(Users registradoPor) {
        this.registradoPor = registradoPor;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Comprobante getComprobante() {
        return comprobante;
    }

    public void setComprobante(Comprobante comprobante) {
        this.comprobante = comprobante;
    }

    public String getJustificacion() {
        return justificacion;
    }

    public void setJustificacion(String justificacion) {
        this.justificacion = justificacion;
    }

    public Users getJustificacionAutorizadaPor() {
        return justificacionAutorizadaPor;
    }

    public void setJustificacionAutorizadaPor(Users justificacionAutorizadaPor) {
        this.justificacionAutorizadaPor = justificacionAutorizadaPor;
    }
}
