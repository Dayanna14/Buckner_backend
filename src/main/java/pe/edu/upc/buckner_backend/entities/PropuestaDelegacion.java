package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "propuesta_delegacion")
public class PropuestaDelegacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPropuesta;

    @ManyToOne
    @JoinColumn(name = "id_candidata", nullable = false)
    private Users candidata; // Beneficiaria que salió en el sorteo

    @Column(name = "fecha_propuesta", nullable = false)
    private LocalDateTime fechaPropuesta;

    @Column(name = "estado", length = 20, nullable = false)
    private String estado; // PENDIENTE, APROBADA, RECHAZADA

    @ManyToOne
    @JoinColumn(name = "id_registrado_por", nullable = false)
    private Users registradoPor; // Administradora que pidió el sorteo

    @Column(name = "observacion", length = 300)
    private String observacion;

    @Column(name = "decidido_por", length = 100)
    private String decididoPor; // Persona del equipo técnico que tomó la decisión (HU-011)

    @Column(name = "fecha_decision")
    private LocalDateTime fechaDecision;

    public PropuestaDelegacion() {
    }

    public PropuestaDelegacion(Long idPropuesta, Users candidata, LocalDateTime fechaPropuesta, String estado,
                               Users registradoPor, String observacion, String decididoPor, LocalDateTime fechaDecision) {
        this.idPropuesta = idPropuesta;
        this.candidata = candidata;
        this.fechaPropuesta = fechaPropuesta;
        this.estado = estado;
        this.registradoPor = registradoPor;
        this.observacion = observacion;
        this.decididoPor = decididoPor;
        this.fechaDecision = fechaDecision;
    }

    public Long getIdPropuesta() {
        return idPropuesta;
    }

    public void setIdPropuesta(Long idPropuesta) {
        this.idPropuesta = idPropuesta;
    }

    public Users getCandidata() {
        return candidata;
    }

    public void setCandidata(Users candidata) {
        this.candidata = candidata;
    }

    public LocalDateTime getFechaPropuesta() {
        return fechaPropuesta;
    }

    public void setFechaPropuesta(LocalDateTime fechaPropuesta) {
        this.fechaPropuesta = fechaPropuesta;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Users getRegistradoPor() {
        return registradoPor;
    }

    public void setRegistradoPor(Users registradoPor) {
        this.registradoPor = registradoPor;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public String getDecididoPor() {
        return decididoPor;
    }

    public void setDecididoPor(String decididoPor) {
        this.decididoPor = decididoPor;
    }

    public LocalDateTime getFechaDecision() {
        return fechaDecision;
    }

    public void setFechaDecision(LocalDateTime fechaDecision) {
        this.fechaDecision = fechaDecision;
    }
}
