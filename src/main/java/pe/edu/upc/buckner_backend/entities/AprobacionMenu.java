package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "aprobacion_menu")
public class AprobacionMenu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAprobacion;

    @ManyToOne
    @JoinColumn(name = "id_menu_semanal", nullable = false)
    private MenuSemanal menuSemanal;

    @ManyToOne
    @JoinColumn(name = "id_registrado_por", nullable = false)
    private Users registradoPor;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "estado", length = 20, nullable = false)
    private String estado; // APROBADO, DEVUELTO

    @Column(name = "observacion", length = 300, nullable = true)
    private String observacion;

    public AprobacionMenu() {
    }

    public Long getIdAprobacion() {
        return idAprobacion;
    }

    public void setIdAprobacion(Long idAprobacion) {
        this.idAprobacion = idAprobacion;
    }

    public MenuSemanal getMenuSemanal() {
        return menuSemanal;
    }

    public void setMenuSemanal(MenuSemanal menuSemanal) {
        this.menuSemanal = menuSemanal;
    }

    public Users getRegistradoPor() {
        return registradoPor;
    }

    public void setRegistradoPor(Users registradoPor) {
        this.registradoPor = registradoPor;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
}
