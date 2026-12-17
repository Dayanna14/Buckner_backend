package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "reporte_mensual")
public class ReporteMensual {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idReporte;

    @Column(name = "mes", length = 7, nullable = false)
    private String mes; // Formato AAAA-MM

    @Column(name = "version", nullable = false)
    private Integer version;

    @Column(name = "total_gastos", precision = 10, scale = 2, nullable = true)
    private BigDecimal totalGastos;

    @Column(name = "estado", length = 20, nullable = false)
    private String estado; // BORRADOR, ENVIADO, APROBADO

    @ManyToOne
    @JoinColumn(name = "id_generado_por", nullable = false)
    private Users generadoPor;

    @Column(name = "fecha_generacion", nullable = false)
    private LocalDateTime fechaGeneracion;

    public ReporteMensual() {
    }

    public Long getIdReporte() {
        return idReporte;
    }

    public void setIdReporte(Long idReporte) {
        this.idReporte = idReporte;
    }

    public String getMes() {
        return mes;
    }

    public void setMes(String mes) {
        this.mes = mes;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public BigDecimal getTotalGastos() {
        return totalGastos;
    }

    public void setTotalGastos(BigDecimal totalGastos) {
        this.totalGastos = totalGastos;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Users getGeneradoPor() {
        return generadoPor;
    }

    public void setGeneradoPor(Users generadoPor) {
        this.generadoPor = generadoPor;
    }

    public LocalDateTime getFechaGeneracion() {
        return fechaGeneracion;
    }

    public void setFechaGeneracion(LocalDateTime fechaGeneracion) {
        this.fechaGeneracion = fechaGeneracion;
    }
}
