package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "revision_item")
public class RevisionItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_revision")
    private int idRevision;

    @ManyToOne
    @JoinColumn(name = "id_entrega", nullable = false)
    private EntregaLimpieza entrega;

    @ManyToOne
    @JoinColumn(name = "id_item", nullable = false)
    private ItemRevisionZona item;

    @Column(name = "ok", nullable = false)
    private Boolean ok;

    public RevisionItem() {
    }
    public RevisionItem(int idRevision, EntregaLimpieza entrega, ItemRevisionZona item, Boolean ok) {
        this.idRevision = idRevision;
        this.entrega = entrega;
        this.item = item;
        this.ok = ok;
    }

    public int getIdRevision() {
        return idRevision;
    }

    public void setIdRevision(int idRevision) {
        this.idRevision = idRevision;
    }

    public EntregaLimpieza getEntrega() {
        return entrega;
    }

    public void setEntrega(EntregaLimpieza entrega) {
        this.entrega = entrega;
    }

    public ItemRevisionZona getItem() {
        return item;
    }

    public void setItem(ItemRevisionZona item) {
        this.item = item;
    }

    public Boolean getOk() {
        return ok;
    }

    public void setOk(Boolean ok) {
        this.ok = ok;
    }
}
