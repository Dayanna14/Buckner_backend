package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "restriccion_alimentaria")
public class RestriccionAlimentaria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idRestriccion;

    @Column(name = "descripcion", length = 100, nullable = false)
    private String descripcion;

    @Column(name = "observaciones", length = 250)
    private String observaciones;

    @Column(name = "activa", nullable = false)
    private Boolean activa = true;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Users user;

    public RestriccionAlimentaria() {
    }

    public RestriccionAlimentaria(Long idRestriccion, String descripcion, String observaciones, Boolean activa, Users user) {
        this.idRestriccion = idRestriccion;
        this.descripcion = descripcion;
        this.observaciones = observaciones;
        this.activa = activa;
        this.user = user;
    }

    public Long getIdRestriccion() {
        return idRestriccion;
    }

    public void setIdRestriccion(Long idRestriccion) {
        this.idRestriccion = idRestriccion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public Boolean getActiva() {
        return activa;
    }

    public void setActiva(Boolean activa) {
        this.activa = activa;
    }

    public Users getUser() {
        return user;
    }

    public void setUser(Users user) {
        this.user = user;
    }
}
