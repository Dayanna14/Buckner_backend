package pe.edu.upc.buckner_backend.dtos;

import java.util.List;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class PlatoMenuDTO {
    private Long idPlatoMenu;

    @NotNull(message = "La fecha del plato en el menú es obligatoria.")
    private LocalDate fecha;

    @NotNull(message = "El indicador de cambio por delegada es obligatorio.")
    private Boolean cambiadoPorDelegada = false;

    @NotNull(message = "El id del menú es obligatorio.")
    private Long idMenu;

    @NotNull(message = "El id del plato es obligatorio.")
    private Long idPlato;

    // Campos informativos al listar
    private String nombrePlato;
    private String tipoProteina;

    // Opcional: si no se envía, se usa la versión VIGENTE del plato
    private Long idVersion;
    private Integer numeroVersion;

    // Solo lectura: restricciones alimentarias sin alternativa registrada
    private List<String> advertencias;

    public Long getIdPlatoMenu() {
        return idPlatoMenu;
    }

    public void setIdPlatoMenu(Long idPlatoMenu) {
        this.idPlatoMenu = idPlatoMenu;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Boolean getCambiadoPorDelegada() {
        return cambiadoPorDelegada;
    }

    public void setCambiadoPorDelegada(Boolean cambiadoPorDelegada) {
        this.cambiadoPorDelegada = cambiadoPorDelegada;
    }

    public Long getIdMenu() {
        return idMenu;
    }

    public void setIdMenu(Long idMenu) {
        this.idMenu = idMenu;
    }

    public Long getIdPlato() {
        return idPlato;
    }

    public void setIdPlato(Long idPlato) {
        this.idPlato = idPlato;
    }

    public String getNombrePlato() {
        return nombrePlato;
    }

    public void setNombrePlato(String nombrePlato) {
        this.nombrePlato = nombrePlato;
    }

    public String getTipoProteina() {
        return tipoProteina;
    }

    public void setTipoProteina(String tipoProteina) {
        this.tipoProteina = tipoProteina;
    }

    public Long getIdVersion() {
        return idVersion;
    }

    public void setIdVersion(Long idVersion) {
        this.idVersion = idVersion;
    }

    public Integer getNumeroVersion() {
        return numeroVersion;
    }

    public void setNumeroVersion(Integer numeroVersion) {
        this.numeroVersion = numeroVersion;
    }

    public List<String> getAdvertencias() {
        return advertencias;
    }

    public void setAdvertencias(List<String> advertencias) {
        this.advertencias = advertencias;
    }
}
