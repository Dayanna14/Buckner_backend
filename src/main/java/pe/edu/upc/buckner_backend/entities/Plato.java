package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "plato")
public class Plato {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPlato;

    @Column(name = "nombre", length = 100, nullable = false, unique = true)
    private String nombre;

    @Column(name = "tipoProteina", length = 50, nullable = false)
    private String tipoProteina;

    @Column(name = "activo", nullable = false)
    private Boolean activo;

    @Column(name = "sugeridoPorIa", nullable = false)
    private Boolean sugeridoPorIa;

    public Plato() {
    }

    public Plato(Long idPlato, String nombre, String tipoProteina, Boolean activo, Boolean sugeridoPorIa) {
        this.idPlato = idPlato;
        this.nombre = nombre;
        this.tipoProteina = tipoProteina;
        this.activo = activo;
        this.sugeridoPorIa = sugeridoPorIa;
    }

    public Long getIdPlato() {
        return idPlato;
    }

    public void setIdPlato(Long idPlato) {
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
