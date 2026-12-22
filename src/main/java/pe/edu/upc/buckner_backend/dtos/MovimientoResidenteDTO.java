package pe.edu.upc.buckner_backend.dtos;

import java.time.LocalDate;

// RF-142: ingreso o egreso de una beneficiaria
public class MovimientoResidenteDTO {
    private String apodo;
    private String tipo;
    private LocalDate fecha;

    public String getApodo() {
        return apodo;
    }

    public void setApodo(String apodo) {
        this.apodo = apodo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }
}
