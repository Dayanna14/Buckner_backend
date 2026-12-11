package pe.edu.upc.buckner_backend.dtos;

public class ItemRevisionZonaListDTO {
    private int idItem;
    private int zonaIdZona;
    private String zonaNombre;
    private String descripcion;
    private Integer orden;

    public ItemRevisionZonaListDTO() {
    }

    public int getIdItem() {
        return idItem;
    }

    public void setIdItem(int idItem) {
        this.idItem = idItem;
    }

    public int getZonaIdZona() {
        return zonaIdZona;
    }

    public void setZonaIdZona(int zonaIdZona) {
        this.zonaIdZona = zonaIdZona;
    }

    public String getZonaNombre() {
        return zonaNombre;
    }

    public void setZonaNombre(String zonaNombre) {
        this.zonaNombre = zonaNombre;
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
