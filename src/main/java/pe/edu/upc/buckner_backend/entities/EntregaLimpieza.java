package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "entrega_limpieza")
public class EntregaLimpieza {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_entrega")
    private int idEntrega;

    @ManyToOne
    @JoinColumn(name = "id_turno", nullable = false)
    private Turno turno;

    @ManyToOne
    @JoinColumn(name = "id_receptora", nullable = false)
    private Users receptora;

    @Column(name = "intento", nullable = false)
    private Integer intento;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    @Column(name = "foto_url", length = 300)
    private String fotoUrl;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "fecha_revision")
    private LocalDateTime fechaRevision;

    @Column(name = "comentario", length = 200)
    private String comentario;

    @ManyToOne
    @JoinColumn(name = "id_admin_resolvio")
    private Users adminResolvio;

    public EntregaLimpieza() {
    }

    public EntregaLimpieza(int idEntrega, Turno turno, Users receptora, Integer intento, String estado, String fotoUrl, LocalDateTime fecha, LocalDateTime fechaRevision, String comentario, Users adminResolvio) {
        this.idEntrega = idEntrega;
        this.turno = turno;
        this.receptora = receptora;
        this.intento = intento;
        this.estado = estado;
        this.fotoUrl = fotoUrl;
        this.fecha = fecha;
        this.fechaRevision = fechaRevision;
        this.comentario = comentario;
        this.adminResolvio = adminResolvio;
    }

    public int getIdEntrega() {
        return idEntrega;
    }

    public void setIdEntrega(int idEntrega) {
        this.idEntrega = idEntrega;
    }

    public Turno getTurno() {
        return turno;
    }

    public void setTurno(Turno turno) {
        this.turno = turno;
    }

    public Users getReceptora() {
        return receptora;
    }

    public void setReceptora(Users receptora) {
        this.receptora = receptora;
    }

    public Integer getIntento() {
        return intento;
    }

    public void setIntento(Integer intento) {
        this.intento = intento;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getFotoUrl() {
        return fotoUrl;
    }

    public void setFotoUrl(String fotoUrl) {
        this.fotoUrl = fotoUrl;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public LocalDateTime getFechaRevision() {
        return fechaRevision;
    }

    public void setFechaRevision(LocalDateTime fechaRevision) {
        this.fechaRevision = fechaRevision;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public Users getAdminResolvio() {
        return adminResolvio;
    }

    public void setAdminResolvio(Users adminResolvio) {
        this.adminResolvio = adminResolvio;
    }
}