package pe.edu.upc.buckner_backend.dtos;

// RF-154: actividades pendientes por tipo y cuántas están vencidas
public class PendientesActividadDTO {
    private String actividad;
    private Long pendientes;
    private Long vencidos;

    public String getActividad() {
        return actividad;
    }

    public void setActividad(String actividad) {
        this.actividad = actividad;
    }

    public Long getPendientes() {
        return pendientes;
    }

    public void setPendientes(Long pendientes) {
        this.pendientes = pendientes;
    }

    public Long getVencidos() {
        return vencidos;
    }

    public void setVencidos(Long vencidos) {
        this.vencidos = vencidos;
    }
}
