package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "entrega_dinero")
public class EntregaDinero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEntregaDinero;

    @ManyToOne
    @JoinColumn(name = "id_lista", nullable = false)
    private ListaCompra lista;

    @Column(name = "monto", precision = 10, scale = 2, nullable = false)
    private BigDecimal monto;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @ManyToOne
    @JoinColumn(name = "id_entregado_por", nullable = false)
    private Users entregadoPor;

    @ManyToOne
    @JoinColumn(name = "id_recibido_por", nullable = false)
    private Users recibidoPor;

    public EntregaDinero() {
    }

    public Long getIdEntregaDinero() {
        return idEntregaDinero;
    }

    public void setIdEntregaDinero(Long idEntregaDinero) {
        this.idEntregaDinero = idEntregaDinero;
    }

    public ListaCompra getLista() {
        return lista;
    }

    public void setLista(ListaCompra lista) {
        this.lista = lista;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public Users getEntregadoPor() {
        return entregadoPor;
    }

    public void setEntregadoPor(Users entregadoPor) {
        this.entregadoPor = entregadoPor;
    }

    public Users getRecibidoPor() {
        return recibidoPor;
    }

    public void setRecibidoPor(Users recibidoPor) {
        this.recibidoPor = recibidoPor;
    }
}
