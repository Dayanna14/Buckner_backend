package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "participacion_actividad")
public class ParticipacionActividad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idParticipacion;

    @Column(name = "tipo_actividad", length = 20, nullable = false)
    private String tipoActividad; // LIMPIEZA, COCINA, COMPRAS, BASURA

    @Column(name = "activa", nullable = false)
    private Boolean activa = true;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Users user;

    public ParticipacionActividad() {
    }

    public ParticipacionActividad(Long idParticipacion, String tipoActividad, Boolean activa, Users user) {
        this.idParticipacion = idParticipacion;
        this.tipoActividad = tipoActividad;
        this.activa = activa;
        this.user = user;
    }

    public Long getIdParticipacion() {
        return idParticipacion;
    }

    public void setIdParticipacion(Long idParticipacion) {
        this.idParticipacion = idParticipacion;
    }

    public String getTipoActividad() {
        return tipoActividad;
    }

    public void setTipoActividad(String tipoActividad) {
        this.tipoActividad = tipoActividad;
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
