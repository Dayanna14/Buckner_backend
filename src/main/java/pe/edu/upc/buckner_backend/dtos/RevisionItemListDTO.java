package pe.edu.upc.buckner_backend.dtos;

public class RevisionItemListDTO {
    private int idRevision;
    private int entregaIdEntrega;
    private int itemIdItem;
    private String itemDescripcion;
    private Boolean ok;

    public RevisionItemListDTO() {
    }

    public int getIdRevision() {
        return idRevision;
    }

    public void setIdRevision(int idRevision) {
        this.idRevision = idRevision;
    }

    public int getEntregaIdEntrega() {
        return entregaIdEntrega;
    }

    public void setEntregaIdEntrega(int entregaIdEntrega) {
        this.entregaIdEntrega = entregaIdEntrega;
    }

    public int getItemIdItem() {
        return itemIdItem;
    }

    public void setItemIdItem(int itemIdItem) {
        this.itemIdItem = itemIdItem;
    }

    public String getItemDescripcion() {
        return itemDescripcion;
    }

    public void setItemDescripcion(String itemDescripcion) {
        this.itemDescripcion = itemDescripcion;
    }

    public Boolean getOk() {
        return ok;
    }

    public void setOk(Boolean ok) {
        this.ok = ok;
    }
}
