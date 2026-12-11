package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.*;

public class PlatoInsertDTO {
    private int idPlato;
    @NotBlank(message = "El campo nombre es obligatorio")
    @Size(max = 80, message = "El campo nombre no puede tener más de 80 caracteres")
    private String nombre;
    @NotBlank(message = "El campo tipo proteina es obligatorio")
    @Size(max = 20, message = "El campo tipo proteina no puede tener más de 20 caracteres")
    private String tipoProteina;
    @NotNull(message = "El campo activo es obligatorio")
    private Boolean activo;
    @NotNull(message = "El campo sugerido por ia es obligatorio")
    private Boolean sugeridoPorIa;

    public PlatoInsertDTO() {
    }

    public int getIdPlato() {
        return idPlato;
    }

    public void setIdPlato(int idPlato) {
        this.idPlato = idPlato;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipoProteina() {
        return tipoProteina;
    }

    public void setTipoProteina(String tipoProteina) {
        this.tipoProteina = tipoProteina;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public Boolean getSugeridoPorIa() {
        return sugeridoPorIa;
    }

    public void setSugeridoPorIa(Boolean sugeridoPorIa) {
        this.sugeridoPorIa = sugeridoPorIa;
    }
}
