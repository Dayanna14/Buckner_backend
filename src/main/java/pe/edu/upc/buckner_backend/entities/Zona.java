package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "zona")
public class Zona {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idZona;

    @Column(name = "nombre", nullable = false, unique = true, length = 80)
    private String nombre;

    @Column(name = "descripcion", length = 255)
    private String descripcion;

    @Column(name = "frecuencia", nullable = false, length = 30)
    private String frecuencia;

    @Column(name = "activa", nullable = false)
    private Boolean activa = true;

    @OneToMany(mappedBy = "zona", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ItemRevisionZona> itemsRevision;

    @OneToMany(mappedBy = "zona", fetch = FetchType.LAZY)
    private List<Turno> turnos;

    public Zona() {
    }

    public Zona(Long idZona, String nombre, String descripcion, String frecuencia, Boolean activa) {
        this.idZona = idZona;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.frecuencia = frecuencia;
        this.activa = activa;
    }

    public Long getIdZona() {
        return idZona;
    }

    public void setIdZona(Long idZona) {
        this.idZona = idZona;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getFrecuencia() {
        return frecuencia;
    }

    public void setFrecuencia(String frecuencia) {
        this.frecuencia = frecuencia;
    }

    public Boolean getActiva() {
        return activa;
    }

    public void setActiva(Boolean activa) {
        this.activa = activa;
    }

    public List<ItemRevisionZona> getItemsRevision() {
        return itemsRevision;
    }

    public void setItemsRevision(List<ItemRevisionZona> itemsRevision) {
        this.itemsRevision = itemsRevision;
    }

    public List<Turno> getTurnos() {
        return turnos;
    }

    public void setTurnos(List<Turno> turnos) {
        this.turnos = turnos;
    }
}
