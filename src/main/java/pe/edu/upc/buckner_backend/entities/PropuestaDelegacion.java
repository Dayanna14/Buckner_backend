package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "propuesta_delegacion")
public class PropuestaDelegacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPropuesta;

    @ManyToOne
    @JoinColumn(name = "id_candidata", nullable = false)
    private Users candidata;

    @Column(name = "fecha_propuesta", nullable = false)
    private LocalDate fechaPropuesta;

    @Column(name = "estado", length = 20, nullable = false)
    private String estado; // PENDIENTE, APROBADA, RECHAZADA

    @ManyToOne
    @JoinColumn(name = "id_registrado_por", nullable = true)
    private Users registradoPor;

    @Column(name = "observacion", length = 300, nullable = true)
    private String observacion;

    public PropuestaDelegacion() {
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

    public LocalDate getFechaPropuesta() {
        return fechaPropuesta;
    }

    public void setFechaPropuesta(LocalDate fechaPropuesta) {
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
}
