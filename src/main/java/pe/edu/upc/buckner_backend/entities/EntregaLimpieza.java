package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "entrega_limpieza")
public class EntregaLimpieza {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEntrega;

    @Column(name = "url_evidencia", nullable = false, length = 500)
    private String urlEvidencia;

    @Column(name = "comentario_usuaria", length = 255)
    private String comentarioUsuaria;

    @Column(name = "fecha_entrega", nullable = false)
    private LocalDateTime fechaEntrega = LocalDateTime.now();

    @Column(name = "estado_revision", nullable = false, length = 30)
    private String estadoRevision = "PENDIENTE";

    @Column(name = "observacion_revision", length = 255)
    private String observacionRevision;

    @Column(name = "fecha_revision")
    private LocalDateTime fechaRevision;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_turno", nullable = false)
    private Turno turno;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_revisora", nullable = true)
    private Users revisora;

    @OneToMany(mappedBy = "entrega", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<RevisionItem> revisionesItem;

    @Column(name = "fecha_limite_revision")
    private LocalDateTime fechaLimiteRevision;

    @Column(name = "fecha_limite_correccion")
    private LocalDateTime fechaLimiteCorreccion;

    @Column(name = "tipo_aceptacion", length = 20)
    private String tipoAceptacion; // EXPRESA o AUTOMATICA

    @Column(name = "motivo_excepcion", length = 300)
    private String motivoExcepcion; // Justificación de plazo excepcional

    @Column(name = "intento")
    private Integer intento = 1; // CA-HU028-04: aumenta cada vez que se pide una nueva revisión


    // Lo que decidió la administración en el desacuerdo: ACEPTAR, NUEVA_CORRECCION o MANTENER_RECHAZO.
    // null = todavía no decide. Se borra cuando la compañera vuelve a revisar.
    @Column(name = "decision_admin", length = 20)
    private String decisionAdmin;

    public EntregaLimpieza() {
    }

    public String getDecisionAdmin() {
        return decisionAdmin;
    }

    public void setDecisionAdmin(String decisionAdmin) {
        this.decisionAdmin = decisionAdmin;
    }

    public EntregaLimpieza(Long idEntrega, String urlEvidencia, String comentarioUsuaria, LocalDateTime fechaEntrega, String estadoRevision, String observacionRevision, LocalDateTime fechaRevision, Turno turno, Users revisora) {
        this.idEntrega = idEntrega;
        this.urlEvidencia = urlEvidencia;
        this.comentarioUsuaria = comentarioUsuaria;
        this.fechaEntrega = fechaEntrega;
        this.estadoRevision = estadoRevision;
        this.observacionRevision = observacionRevision;
        this.fechaRevision = fechaRevision;
        this.turno = turno;
        this.revisora = revisora;
    }

    public Long getIdEntrega() {
        return idEntrega;
    }

    public void setIdEntrega(Long idEntrega) {
        this.idEntrega = idEntrega;
    }

    public String getUrlEvidencia() {
        return urlEvidencia;
    }

    public void setUrlEvidencia(String urlEvidencia) {
        this.urlEvidencia = urlEvidencia;
    }

    public String getComentarioUsuaria() {
        return comentarioUsuaria;
    }

    public void setComentarioUsuaria(String comentarioUsuaria) {
        this.comentarioUsuaria = comentarioUsuaria;
    }

    public LocalDateTime getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(LocalDateTime fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public String getEstadoRevision() {
        return estadoRevision;
    }

    public void setEstadoRevision(String estadoRevision) {
        this.estadoRevision = estadoRevision;
    }

    public String getObservacionRevision() {
        return observacionRevision;
    }

    public void setObservacionRevision(String observacionRevision) {
        this.observacionRevision = observacionRevision;
    }

    public LocalDateTime getFechaRevision() {
        return fechaRevision;
    }

    public void setFechaRevision(LocalDateTime fechaRevision) {
        this.fechaRevision = fechaRevision;
    }

    public Turno getTurno() {
        return turno;
    }

    public void setTurno(Turno turno) {
        this.turno = turno;
    }

    public Users getRevisora() {
        return revisora;
    }

    public void setRevisora(Users revisora) {
        this.revisora = revisora;
    }

    public List<RevisionItem> getRevisionesItem() {
        return revisionesItem;
    }

    public void setRevisionesItem(List<RevisionItem> revisionesItem) {
        this.revisionesItem = revisionesItem;
    }

    public LocalDateTime getFechaLimiteRevision() {
        return fechaLimiteRevision;
    }

    public void setFechaLimiteRevision(LocalDateTime fechaLimiteRevision) {
        this.fechaLimiteRevision = fechaLimiteRevision;
    }

    public LocalDateTime getFechaLimiteCorreccion() {
        return fechaLimiteCorreccion;
    }

    public void setFechaLimiteCorreccion(LocalDateTime fechaLimiteCorreccion) {
        this.fechaLimiteCorreccion = fechaLimiteCorreccion;
    }

    public String getTipoAceptacion() {
        return tipoAceptacion;
    }

    public void setTipoAceptacion(String tipoAceptacion) {
        this.tipoAceptacion = tipoAceptacion;
    }

    public String getMotivoExcepcion() {
        return motivoExcepcion;
    }

    public void setMotivoExcepcion(String motivoExcepcion) {
        this.motivoExcepcion = motivoExcepcion;
    }

    public Integer getIntento() {
        return intento;
    }

    public void setIntento(Integer intento) {
        this.intento = intento;
    }
}
