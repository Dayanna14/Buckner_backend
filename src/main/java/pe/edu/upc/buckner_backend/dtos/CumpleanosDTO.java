package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.Pattern;

// Día y mes del cumpleaños ("MM-dd"). Vacío o null lo borra. El año no se pide.
public class CumpleanosDTO {
    @Pattern(regexp = "^$|^(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$", message = "El cumpleaños debe tener mes y día (MM-DD).")
    private String cumpleanos;

    public String getCumpleanos() {
        return cumpleanos;
    }

    public void setCumpleanos(String cumpleanos) {
        this.cumpleanos = cumpleanos;
    }
}
