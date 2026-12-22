package pe.edu.upc.buckner_backend.dtos;

import java.time.LocalDate;

// RF-153: beneficiaria que sale pronto y sus turnos pendientes después del egreso
public class EgresoProximoDTO {
    private Long idUsuario;
    private String apodo;
    private LocalDate fechaEgreso;
    private Long turnosPendientes;

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getApodo() {
        return apodo;
    }

    public void setApodo(String apodo) {
        this.apodo = apodo;
    }

    public LocalDate getFechaEgreso() {
        return fechaEgreso;
    }

    public void setFechaEgreso(LocalDate fechaEgreso) {
        this.fechaEgreso = fechaEgreso;
    }

    public Long getTurnosPendientes() {
        return turnosPendientes;
    }

    public void setTurnosPendientes(Long turnosPendientes) {
        this.turnosPendientes = turnosPendientes;
    }
}
