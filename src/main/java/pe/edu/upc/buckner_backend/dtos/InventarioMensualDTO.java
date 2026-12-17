package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class InventarioMensualDTO {

    private Long idInventario;

    @NotBlank(message = "El campo mes es obligatorio.")
    private String mes;

    @NotNull(message = "El campo fechaConteo es obligatorio.")
    private LocalDate fechaConteo;

    private String estado;

    @NotNull(message = "La usuaria (idRegistradoPor) es obligatorio.")
    private Long idRegistradoPor;

    private String apodoRegistradoPor;

    public Long getIdInventario() {
        return idInventario;
    }

    public void setIdInventario(Long idInventario) {
        this.idInventario = idInventario;
    }

    public String getMes() {
        return mes;
    }

    public void setMes(String mes) {
        this.mes = mes;
    }

    public LocalDate getFechaConteo() {
        return fechaConteo;
    }

    public void setFechaConteo(LocalDate fechaConteo) {
        this.fechaConteo = fechaConteo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Long getIdRegistradoPor() {
        return idRegistradoPor;
    }

    public void setIdRegistradoPor(Long idRegistradoPor) {
        this.idRegistradoPor = idRegistradoPor;
    }

    public String getApodoRegistradoPor() {
        return apodoRegistradoPor;
    }

    public void setApodoRegistradoPor(String apodoRegistradoPor) {
        this.apodoRegistradoPor = apodoRegistradoPor;
    }
}
