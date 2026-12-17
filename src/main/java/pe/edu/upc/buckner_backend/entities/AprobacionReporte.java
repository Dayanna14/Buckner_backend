package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "aprobacion_reporte")
public class AprobacionReporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAprobacionReporte;

    @ManyToOne
    @JoinColumn(name = "id_reporte", nullable = false)
    private ReporteMensual reporte;

    @ManyToOne
    @JoinColumn(name = "id_aprobado_por", nullable = false)
    private Users aprobadoPor;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "estado", length = 20, nullable = false)
    private String estado; // APROBADO, OBSERVADO

    @Column(name = "observacion", length = 300, nullable = true)
    private String observacion;

    public AprobacionReporte() {
    }

    public Long getIdAprobacionReporte() {
        return idAprobacionReporte;
    }

    public void setIdAprobacionReporte(Long idAprobacionReporte) {
        this.idAprobacionReporte = idAprobacionReporte;
    }

    public ReporteMensual getReporte() {
        return reporte;
    }

    public void setReporte(ReporteMensual reporte) {
        this.reporte = reporte;
    }

    public Users getAprobadoPor() {
        return aprobadoPor;
    }

    public void setAprobadoPor(Users aprobadoPor) {
        this.aprobadoPor = aprobadoPor;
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
