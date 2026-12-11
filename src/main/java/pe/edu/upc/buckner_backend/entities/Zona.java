package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "zona")
public class Zona {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_zona")
    private int idZona;

    @Column(name = "nombre", nullable = false, length = 40)
    private String nombre;

    @Column(name = "activa", nullable = false)
    private Boolean activa;

    @Column(name = "orden")
    private Integer orden;

    public Zona() {
    }

    public Zona(int idZona, String nombre, Boolean activa, Integer orden) {
        this.idZona = idZona;
        this.nombre = nombre;
        this.activa = activa;
        this.orden = orden;
    }

    public int getIdZona() {
        return idZona;
    }

    public void setIdZona(int idZona) {
        this.idZona = idZona;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Boolean getActiva() {
        return activa;
    }

    public void setActiva(Boolean activa) {
        this.activa = activa;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }
}
