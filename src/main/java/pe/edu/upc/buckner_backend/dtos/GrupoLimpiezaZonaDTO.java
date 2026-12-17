package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotNull;

public class GrupoLimpiezaZonaDTO {

    private Long idGrupoZona;

    @NotNull(message = "El grupo de limpieza (idGrupo) es obligatorio.")
    private Long idGrupo;

    @NotNull(message = "La zona (idZona) es obligatorio.")
    private Long idZona;

    public Long getIdGrupoZona() {
        return idGrupoZona;
    }

    public void setIdGrupoZona(Long idGrupoZona) {
        this.idGrupoZona = idGrupoZona;
    }

    public Long getIdGrupo() {
        return idGrupo;
    }

    public void setIdGrupo(Long idGrupo) {
        this.idGrupo = idGrupo;
    }

    public Long getIdZona() {
        return idZona;
    }

    public void setIdZona(Long idZona) {
        this.idZona = idZona;
    }
}
