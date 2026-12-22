package pe.edu.upc.buckner_backend.dtos;

import java.time.LocalDate;

// RN-55 / HU-034: plato del menú que ya se preparó en los días anteriores
public class PlatoRepetidoDTO {
    private LocalDate fecha;
    private String plato;
    private LocalDate ultimaVez;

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

    public LocalDate getUltimaVez() {
        return ultimaVez;
    }

    public void setUltimaVez(LocalDate ultimaVez) {
        this.ultimaVez = ultimaVez;
    }
}
