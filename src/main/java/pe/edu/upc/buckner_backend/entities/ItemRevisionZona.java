package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "item_revision_zona")
public class ItemRevisionZona {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idItem;

    @Column(name = "descripcion", nullable = false, length = 200)
    private String descripcion;

    @Column(name = "obligatorio", nullable = false)
    private Boolean obligatorio = true;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_zona", nullable = false)
    private Zona zona;

    @OneToMany(mappedBy = "itemRevision", fetch = FetchType.LAZY)
    private List<RevisionItem> revisiones;

    public ItemRevisionZona() {
    }

    public ItemRevisionZona(Long idItem, String descripcion, Boolean obligatorio, Boolean activo, Zona zona) {
        this.idItem = idItem;
        this.descripcion = descripcion;
        this.obligatorio = obligatorio;
        this.activo = activo;
        this.zona = zona;
    }

    public Long getIdItem() {
        return idItem;
    }

    public void setIdItem(Long idItem) {
        this.idItem = idItem;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Boolean getObligatorio() {
        return obligatorio;
    }

    public void setObligatorio(Boolean obligatorio) {
        this.obligatorio = obligatorio;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public Zona getZona() {
        return zona;
    }

    public void setZona(Zona zona) {
        this.zona = zona;
    }

    public List<RevisionItem> getRevisiones() {
        return revisiones;
    }

    public void setRevisiones(List<RevisionItem> revisiones) {
        this.revisiones = revisiones;
    }
}
