package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;

// RF-152: rendición sin aprobar o con saldo sin devolver
public class RendicionPendienteDTO {
    private Long idRendicion;
    private Long idLista;
    private String responsable;
    private BigDecimal totalRecibido;
    private BigDecimal totalGastado;
    private BigDecimal saldo;
    private BigDecimal montoDevuelto;
    private String estado;

    public Long getIdRendicion() {
        return idRendicion;
    }

    public void setIdRendicion(Long idRendicion) {
        this.idRendicion = idRendicion;
    }

    public Long getIdLista() {
        return idLista;
    }

    public void setIdLista(Long idLista) {
        this.idLista = idLista;
    }

    public String getResponsable() {
        return responsable;
    }

    public void setResponsable(String responsable) {
        this.responsable = responsable;
    }

    public BigDecimal getTotalRecibido() {
        return totalRecibido;
    }

    public void setTotalRecibido(BigDecimal totalRecibido) {
        this.totalRecibido = totalRecibido;
    }

    public BigDecimal getTotalGastado() {
        return totalGastado;
    }

    public void setTotalGastado(BigDecimal totalGastado) {
        this.totalGastado = totalGastado;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public BigDecimal getMontoDevuelto() {
        return montoDevuelto;
    }

    public void setMontoDevuelto(BigDecimal montoDevuelto) {
        this.montoDevuelto = montoDevuelto;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
