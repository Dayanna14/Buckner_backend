package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;

// Gasto de compras por mes y tipo de lista (frontend: /api/reportes/gasto-por-mes)
public class GastoMensualDTO {
    private String mes;
    private String tipo;
    private BigDecimal gasto;
    private Long facturas;

    public String getMes() {
        return mes;
    }

    public void setMes(String mes) {
        this.mes = mes;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getGasto() {
        return gasto;
    }

    public void setGasto(BigDecimal gasto) {
        this.gasto = gasto;
    }

    public Long getFacturas() {
        return facturas;
    }

    public void setFacturas(Long facturas) {
        this.facturas = facturas;
    }
}
