package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotNull;

public class RevisionItemDTO {
    private Long idRevisionItem;

    @NotNull(message = "El campo cumplido es obligatorio.")
    private Boolean cumplido;

    private String observacion;

    @NotNull(message = "El id de la entrega es obligatorio.")
    private Long idEntrega;

    @NotNull(message = "El id del ítem de revisión es obligatorio.")
    private Long idItem;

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

    public Long getIdEntrega() {
        return idEntrega;
    }

    public void setIdEntrega(Long idEntrega) {
        this.idEntrega = idEntrega;
    }

    public Long getIdItem() {
        return idItem;
    }

    public void setIdItem(Long idItem) {
        this.idItem = idItem;
    }
}
