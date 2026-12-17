package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "rendicion_compra")
public class RendicionCompra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idRendicion;

    @ManyToOne
    @JoinColumn(name = "id_lista", nullable = false)
    private ListaCompra lista;

    @Column(name = "total_recibido", precision = 10, scale = 2, nullable = false)
    private BigDecimal totalRecibido;

    @Column(name = "total_gastado", precision = 10, scale = 2, nullable = false)
    private BigDecimal totalGastado;

    @Column(name = "saldo_calculado", precision = 10, scale = 2, nullable = false)
    private BigDecimal saldoCalculado; // Se calcula: recibido - gastado

    @Column(name = "estado", length = 20, nullable = false)
    private String estado; // PENDIENTE, OBSERVADA, APROBADA

    @ManyToOne
    @JoinColumn(name = "id_revisado_por", nullable = true)
    private Users revisadoPor;

    @Column(name = "fecha_revision", nullable = true)
    private LocalDateTime fechaRevision;

    @Column(name = "monto_devuelto", precision = 10, scale = 2, nullable = true)
    private BigDecimal montoDevuelto; // Dinero que la beneficiaria devolvió

    @ManyToOne
    @JoinColumn(name = "id_devolucion_confirmada_por", nullable = true)
    private Users devolucionConfirmadaPor;

    public RendicionCompra() {
    }

    public Long getIdRendicion() {
        return idRendicion;
    }

    public void setIdRendicion(Long idRendicion) {
        this.idRendicion = idRendicion;
    }

    public ListaCompra getLista() {
        return lista;
    }

    public void setLista(ListaCompra lista) {
        this.lista = lista;
    }

    public BigDecimal getTotalRecibido() {
        return totalRecibido;
    }

    public void setTotalRecibido(BigDecimal totalRecibido) {
        this.totalRecibido = totalRecibido;
    }

    public BigDecimal getTotalGastado() {
        return totalGastado;
    }

    public void setTotalGastado(BigDecimal totalGastado) {
        this.totalGastado = totalGastado;
    }

    public BigDecimal getSaldoCalculado() {
        return saldoCalculado;
    }

    public void setSaldoCalculado(BigDecimal saldoCalculado) {
        this.saldoCalculado = saldoCalculado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Users getRevisadoPor() {
        return revisadoPor;
    }

    public void setRevisadoPor(Users revisadoPor) {
        this.revisadoPor = revisadoPor;
    }

    public LocalDateTime getFechaRevision() {
        return fechaRevision;
    }

    public void setFechaRevision(LocalDateTime fechaRevision) {
        this.fechaRevision = fechaRevision;
    }

    public BigDecimal getMontoDevuelto() {
        return montoDevuelto;
    }

    public void setMontoDevuelto(BigDecimal montoDevuelto) {
        this.montoDevuelto = montoDevuelto;
    }

    public Users getDevolucionConfirmadaPor() {
        return devolucionConfirmadaPor;
    }

    public void setDevolucionConfirmadaPor(Users devolucionConfirmadaPor) {
        this.devolucionConfirmadaPor = devolucionConfirmadaPor;
    }
}
