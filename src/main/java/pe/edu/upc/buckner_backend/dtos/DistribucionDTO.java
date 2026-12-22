package pe.edu.upc.buckner_backend.dtos;

// RF-147: cuántas responsabilidades tiene cada beneficiaria por actividad
public class DistribucionDTO {
    private String apodo;
    private String actividad;
    private Long cantidad;

    public String getApodo() {
        return apodo;
    }

    public void setApodo(String apodo) {
        this.apodo = apodo;
    }

    public String getActividad() {
        return actividad;
    }

    public void setActividad(String actividad) {
        this.actividad = actividad;
    }

    public Long getCantidad() {
        return cantidad;
    }

    public void setCantidad(Long cantidad) {
        this.cantidad = cantidad;
    }
}
