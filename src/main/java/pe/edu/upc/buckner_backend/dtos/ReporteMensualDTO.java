package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public class ReporteMensualDTO {

    private Long idReporte;

    @NotBlank(message = "El campo mes es obligatorio.")
    @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "El mes debe tener el formato AAAA-MM.")
    private String mes;

    private Integer version;

    private BigDecimal totalGastos;

    private String estado;

    @NotNull(message = "La usuaria (idGeneradoPor) es obligatorio.")
    private Long idGeneradoPor;

    private String apodoGeneradoPor;

    private LocalDateTime fechaGeneracion;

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

    public Long getIdGeneradoPor() {
        return idGeneradoPor;
    }

    public void setIdGeneradoPor(Long idGeneradoPor) {
        this.idGeneradoPor = idGeneradoPor;
    }

    public String getApodoGeneradoPor() {
        return apodoGeneradoPor;
    }

    public void setApodoGeneradoPor(String apodoGeneradoPor) {
        this.apodoGeneradoPor = apodoGeneradoPor;
    }

    public LocalDateTime getFechaGeneracion() {
        return fechaGeneracion;
    }

    public void setFechaGeneracion(LocalDateTime fechaGeneracion) {
        this.fechaGeneracion = fechaGeneracion;
    }
}
