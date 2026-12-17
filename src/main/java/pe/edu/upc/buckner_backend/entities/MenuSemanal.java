package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "menu_semanal")
public class MenuSemanal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMenuSemanal;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "estado", length = 20, nullable = false)
    private String estado; // BORRADOR, PROPUESTO, APROBADO, PUBLICADO

    @Column(name = "version", nullable = false)
    private Integer version;

    @ManyToOne
    @JoinColumn(name = "id_generado_por", nullable = false)
    private Users generadoPor;

    @ManyToOne
    @JoinColumn(name = "id_aprobado_por", nullable = true)
    private Users aprobadoPor;

    @Column(name = "fecha_aprobacion", nullable = true)
    private LocalDateTime fechaAprobacion;

    @Column(name = "fecha_publicacion", nullable = true)
    private LocalDateTime fechaPublicacion;

    public MenuSemanal() {
    }

    public Long getIdMenuSemanal() {
        return idMenuSemanal;
    }

    public void setIdMenuSemanal(Long idMenuSemanal) {
        this.idMenuSemanal = idMenuSemanal;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public Users getGeneradoPor() {
        return generadoPor;
    }

    public void setGeneradoPor(Users generadoPor) {
        this.generadoPor = generadoPor;
    }

    public Users getAprobadoPor() {
        return aprobadoPor;
    }

    public void setAprobadoPor(Users aprobadoPor) {
        this.aprobadoPor = aprobadoPor;
    }

    public LocalDateTime getFechaAprobacion() {
        return fechaAprobacion;
    }

    public void setFechaAprobacion(LocalDateTime fechaAprobacion) {
        this.fechaAprobacion = fechaAprobacion;
    }

    public LocalDateTime getFechaPublicacion() {
        return fechaPublicacion;
    }

    public void setFechaPublicacion(LocalDateTime fechaPublicacion) {
        this.fechaPublicacion = fechaPublicacion;
    }
}
