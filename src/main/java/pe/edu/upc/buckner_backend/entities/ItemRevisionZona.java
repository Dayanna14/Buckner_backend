package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "item_revision_zona")
public class ItemRevisionZona {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_item")
    private int idItem;

    @ManyToOne
    @JoinColumn(name = "id_zona", nullable = false)
    private Zona zona;

    @Column(name = "descripcion", nullable = false, length = 80)
    private String descripcion;

    @Column(name = "orden")
    private Integer orden;

    public ItemRevisionZona() {
    }

    public ItemRevisionZona(int idItem, Zona zona, String descripcion, Integer orden) {
        this.idItem = idItem;
        this.zona = zona;
        this.descripcion = descripcion;
        this.orden = orden;
    }

    public int getIdItem() {
        return idItem;
    }

    public void setIdItem(int idItem) {
        this.idItem = idItem;
    }

    public Zona getZona() {
        return zona;
    }

    public void setZona(Zona zona) {
        this.zona = zona;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }
}
