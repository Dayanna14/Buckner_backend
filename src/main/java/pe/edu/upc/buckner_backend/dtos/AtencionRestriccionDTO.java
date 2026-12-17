package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class AtencionRestriccionDTO {

    private Long idAtencion;

    @NotNull(message = "El plato del menú (idPlatoMenu) es obligatorio.")
    private Long idPlatoMenu;

    @NotNull(message = "La restricción alimentaria (idRestriccion) es obligatorio.")
    private Long idRestriccion;

    @NotBlank(message = "El campo alternativa es obligatorio.")
    private String alternativa;

    @NotNull(message = "La usuaria (idRegistradoPor) es obligatorio.")
    private Long idRegistradoPor;

    private String apodoRegistradoPor;

    private LocalDateTime fechaRegistro;

    public Long getIdAtencion() {
        return idAtencion;
    }

    public void setIdAtencion(Long idAtencion) {
        this.idAtencion = idAtencion;
    }

    public Long getIdPlatoMenu() {
        return idPlatoMenu;
    }

    public void setIdPlatoMenu(Long idPlatoMenu) {
        this.idPlatoMenu = idPlatoMenu;
    }

    public Long getIdRestriccion() {
        return idRestriccion;
    }

    public void setIdRestriccion(Long idRestriccion) {
        this.idRestriccion = idRestriccion;
    }

    public String getAlternativa() {
        return alternativa;
    }

    public void setAlternativa(String alternativa) {
        this.alternativa = alternativa;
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

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}
