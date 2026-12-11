package pe.edu.upc.buckner_backend.dtos;

public class PlatoListDTO {
    private int idPlato;
    private String nombre;
    private String tipoProteina;
    private Boolean activo;
    private Boolean sugeridoPorIa;

    public PlatoListDTO() {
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
