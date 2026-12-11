package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "plato")
public class Plato {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plato")
    private int idPlato;

    @Column(name = "nombre", nullable = false, unique = true, length = 80)
    private String nombre;

    @Column(name = "tipo_proteina", nullable = false, length = 20)
    private String tipoProteina;

    @Column(name = "activo", nullable = false)
    private Boolean activo;

    @Column(name = "sugerido_por_ia", nullable = false)
    private Boolean sugeridoPorIa;

    public Plato() {
    }

    public Plato(int idPlato, String nombre, String tipoProteina, Boolean activo, Boolean sugeridoPorIa) {
        this.idPlato = idPlato;
        this.nombre = nombre;
        this.tipoProteina = tipoProteina;
        this.activo = activo;
        this.sugeridoPorIa = sugeridoPorIa;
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
