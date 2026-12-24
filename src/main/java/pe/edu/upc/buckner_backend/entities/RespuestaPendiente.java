package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// Una fila por cada chica que debe responder un pendiente: queda la hora en que lo vio y lo que respondió
@Entity
@Table(name = "respuesta_pendiente",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_pendiente", "id_usuario"}))
public class RespuestaPendiente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idRespuesta;

    @ManyToOne
    @JoinColumn(name = "id_pendiente", nullable = false)
    private PendienteCasa pendiente;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Users usuario;

    @Column(name = "respuesta", length = 20)
    private String respuesta; // ES_MIO, NO_ES_MIO, ENTERADA; null = todavía no responde

    @Column(name = "fecha_visto")
    private LocalDateTime fechaVisto;

    @Column(name = "fecha_respuesta")
    private LocalDateTime fechaRespuesta;

    @Column(name = "ultimo_aviso")
    private LocalDateTime ultimoAviso;

    @Column(name = "veces_avisada", nullable = false)
    private Integer vecesAvisada;

    public RespuestaPendiente() {
    }

    public Long getIdRespuesta() {
        return idRespuesta;
    }

    public void setIdRespuesta(Long idRespuesta) {
        this.idRespuesta = idRespuesta;
    }

    public PendienteCasa getPendiente() {
        return pendiente;
    }

    public void setPendiente(PendienteCasa pendiente) {
        this.pendiente = pendiente;
    }

    public Users getUsuario() {
        return usuario;
    }

    public void setUsuario(Users usuario) {
        this.usuario = usuario;
    }

    public String getRespuesta() {
        return respuesta;
    }

    public void setRespuesta(String respuesta) {
        this.respuesta = respuesta;
    }

    public LocalDateTime getFechaVisto() {
        return fechaVisto;
    }

    public void setFechaVisto(LocalDateTime fechaVisto) {
        this.fechaVisto = fechaVisto;
    }

    public LocalDateTime getFechaRespuesta() {
        return fechaRespuesta;
    }

    public void setFechaRespuesta(LocalDateTime fechaRespuesta) {
        this.fechaRespuesta = fechaRespuesta;
    }

    public LocalDateTime getUltimoAviso() {
        return ultimoAviso;
    }

    public void setUltimoAviso(LocalDateTime ultimoAviso) {
        this.ultimoAviso = ultimoAviso;
    }

    public Integer getVecesAvisada() {
        return vecesAvisada;
    }

    public void setVecesAvisada(Integer vecesAvisada) {
        this.vecesAvisada = vecesAvisada;
    }
}
