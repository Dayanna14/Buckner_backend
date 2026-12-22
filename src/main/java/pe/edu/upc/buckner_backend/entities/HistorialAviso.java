package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// HU-076 y HU-077 / RF-120: cada modificación o retiro de un aviso guarda cómo estaba antes y quién lo cambió
@Entity
@Table(name = "historial_aviso")
public class HistorialAviso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idHistorialAviso;

    @ManyToOne
    @JoinColumn(name = "id_aviso", nullable = false)
    private Aviso aviso;

    @Column(name = "accion", length = 20, nullable = false)
    private String accion; // MODIFICACION, RETIRO

    @Column(name = "titulo_anterior", length = 120, nullable = false)
    private String tituloAnterior;

    @Column(name = "mensaje_anterior", length = 1000, nullable = false)
    private String mensajeAnterior;

    @Column(name = "tipo_anterior", length = 30, nullable = false)
    private String tipoAnterior;

    @Column(name = "activo_anterior", nullable = false)
    private Boolean activoAnterior;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Users usuario; // quien hizo el cambio

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    public HistorialAviso() {
    }

    public Long getIdHistorialAviso() {
        return idHistorialAviso;
    }

    public void setIdHistorialAviso(Long idHistorialAviso) {
        this.idHistorialAviso = idHistorialAviso;
    }

    public Aviso getAviso() {
        return aviso;
    }

    public void setAviso(Aviso aviso) {
        this.aviso = aviso;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    public String getTituloAnterior() {
        return tituloAnterior;
    }

    public void setTituloAnterior(String tituloAnterior) {
        this.tituloAnterior = tituloAnterior;
    }

    public String getMensajeAnterior() {
        return mensajeAnterior;
    }

    public void setMensajeAnterior(String mensajeAnterior) {
        this.mensajeAnterior = mensajeAnterior;
    }

    public String getTipoAnterior() {
        return tipoAnterior;
    }

    public void setTipoAnterior(String tipoAnterior) {
        this.tipoAnterior = tipoAnterior;
    }

    public Boolean getActivoAnterior() {
        return activoAnterior;
    }

    public void setActivoAnterior(Boolean activoAnterior) {
        this.activoAnterior = activoAnterior;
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
