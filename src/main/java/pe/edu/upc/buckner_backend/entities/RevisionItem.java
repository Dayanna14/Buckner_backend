package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "revision_item")
public class RevisionItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idRevisionItem;

    @Column(name = "cumplido", nullable = false)
    private Boolean cumplido;

    @Column(name = "observacion", length = 255)
    private String observacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_entrega", nullable = false)
    private EntregaLimpieza entrega;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_item", nullable = false)
    private ItemRevisionZona itemRevision;

    public RevisionItem() {
    }

    public RevisionItem(Long idRevisionItem, Boolean cumplido, String observacion, EntregaLimpieza entrega, ItemRevisionZona itemRevision) {
        this.idRevisionItem = idRevisionItem;
        this.cumplido = cumplido;
        this.observacion = observacion;
        this.entrega = entrega;
        this.itemRevision = itemRevision;
    }

    public Long getIdRevisionItem() {
        return idRevisionItem;
    }

    public void setIdRevisionItem(Long idRevisionItem) {
        this.idRevisionItem = idRevisionItem;
    }

    public Boolean getCumplido() {
        return cumplido;
    }

    public void setCumplido(Boolean cumplido) {
        this.cumplido = cumplido;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public EntregaLimpieza getEntrega() {
        return entrega;
    }

    public void setEntrega(EntregaLimpieza entrega) {
        this.entrega = entrega;
    }

    public ItemRevisionZona getItemRevision() {
        return itemRevision;
    }

    public void setItemRevision(ItemRevisionZona itemRevision) {
        this.itemRevision = itemRevision;
    }
}
