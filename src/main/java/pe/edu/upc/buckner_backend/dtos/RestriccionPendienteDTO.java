package pe.edu.upc.buckner_backend.dtos;

import java.time.LocalDate;

// RN-56 / HU-036: restricción de un plato del menú que aún no tiene alternativa
public class RestriccionPendienteDTO {
    private Long idPlatoMenu;
    private LocalDate fecha;
    private String plato;
    private String apodo;
    private String restriccion;

    public Long getIdPlatoMenu() {
        return idPlatoMenu;
    }

    public void setIdPlatoMenu(Long idPlatoMenu) {
        this.idPlatoMenu = idPlatoMenu;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getPlato() {
        return plato;
    }

    public void setPlato(String plato) {
        this.plato = plato;
    }

    public String getApodo() {
        return apodo;
    }

    public void setApodo(String apodo) {
        this.apodo = apodo;
    }

    public String getRestriccion() {
        return restriccion;
    }

    public void setRestriccion(String restriccion) {
        this.restriccion = restriccion;
    }
}
