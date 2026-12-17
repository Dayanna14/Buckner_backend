package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "historial_gasto")
public class HistorialGasto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idHistorialGasto;

    @ManyToOne
    @JoinColumn(name = "id_gasto", nullable = false)
    private Gasto gasto;

    @Column(name = "accion", length = 20, nullable = false)
    private String accion; // CORRECCION, ANULACION

    @Column(name = "detalle", length = 300, nullable = true)
    private String detalle;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Users usuario;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    public HistorialGasto() {
    }

    public Long getIdHistorialGasto() {
        return idHistorialGasto;
    }

    public void setIdHistorialGasto(Long idHistorialGasto) {
        this.idHistorialGasto = idHistorialGasto;
    }

    public Gasto getGasto() {
        return gasto;
    }

    public void setGasto(Gasto gasto) {
        this.gasto = gasto;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public Users getUsuario() {
        return usuario;
    }

    public void setUsuario(Users usuario) {
        this.usuario = usuario;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
}
