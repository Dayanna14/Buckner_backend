package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.*;

public class RevisionItemInsertDTO {
    private int idRevision;
    @NotNull(message = "El id de entrega es obligatorio")
    private Integer entregaIdEntrega;
    @NotNull(message = "El id de item es obligatorio")
    private Integer itemIdItem;
    @NotNull(message = "El campo ok es obligatorio")
    private Boolean ok;

    public RevisionItemInsertDTO() {
    }

    public int getIdRevision() {
        return idRevision;
    }

    public void setIdRevision(int idRevision) {
        this.idRevision = idRevision;
    }

    public Integer getEntregaIdEntrega() {
        return entregaIdEntrega;
    }

    public void setEntregaIdEntrega(Integer entregaIdEntrega) {
        this.entregaIdEntrega = entregaIdEntrega;
    }

    public Integer getItemIdItem() {
        return itemIdItem;
    }

    public void setItemIdItem(Integer itemIdItem) {
        this.itemIdItem = itemIdItem;
    }

    public Boolean getOk() {
        return ok;
    }

    public void setOk(Boolean ok) {
        this.ok = ok;
    }
}
