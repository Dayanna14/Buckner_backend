package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "devolucion_dinero")
public class DevolucionDinero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDevolucion;

    @ManyToOne
    @JoinColumn(name = "id_rendicion", nullable = false)
    private RendicionCompra rendicion;

    @Column(name = "monto", precision = 10, scale = 2, nullable = false)
    private BigDecimal monto;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @ManyToOne
    @JoinColumn(name = "id_confirmado_por", nullable = true)
    private Users confirmadoPor;

    public DevolucionDinero() {
    }

    public Long getIdDevolucion() {
        return idDevolucion;
    }

    public void setIdDevolucion(Long idDevolucion) {
        this.idDevolucion = idDevolucion;
    }

    public RendicionCompra getRendicion() {
        return rendicion;
    }

    public void setRendicion(RendicionCompra rendicion) {
        this.rendicion = rendicion;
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

    public Users getConfirmadoPor() {
        return confirmadoPor;
    }

    public void setConfirmadoPor(Users confirmadoPor) {
        this.confirmadoPor = confirmadoPor;
    }
}
