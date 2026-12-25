package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

// Lo justo para reconocer un comprobante que ya estaba subido
public class ComprobanteRepetidoDTO {
    private String apodo;
    private LocalDate fecha;
    private String tienda;
    private BigDecimal total;

    public String getApodo() {
        return apodo;
    }

    public void setApodo(String apodo) {
        this.apodo = apodo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getTienda() {
        return tienda;
    }

    public void setTienda(String tienda) {
        this.tienda = tienda;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }
}
