package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;

// RF-150 y RF-151: total de dinero por categoría o por mes
public class MontoDTO {
    private String nombre;
    private BigDecimal monto;
    private Long registros;

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public Long getRegistros() {
        return registros;
    }

    public void setRegistros(Long registros) {
        this.registros = registros;
    }
}
