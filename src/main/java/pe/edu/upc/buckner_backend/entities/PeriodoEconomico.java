package pe.edu.upc.buckner_backend.entities;

import java.time.LocalDateTime;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

// El dinero de un mes: lo que llegó, la comisión del banco y lo que se devolvió.
// Lo gastado no se guarda aquí: se suma de los gastos de ese mes para que siempre cuadre
@Entity
@Table(name = "periodo_economico")
public class PeriodoEconomico {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_periodo_economico")
    private Long idPeriodo;

    @Column(name = "mes", length = 7, nullable = false, unique = true)
    private String mes; // Formato AAAA-MM

    @Column(name = "monto_recibido", precision = 10, scale = 2, nullable = false)
    private BigDecimal montoRecibido = BigDecimal.ZERO;

    @Column(name = "fecha_recepcion")
    private LocalDate fechaRecepcion;

    @Column(name = "comision_bancaria", precision = 10, scale = 2, nullable = false)
    private BigDecimal comisionBancaria = BigDecimal.ZERO;

    @Column(name = "monto_devuelto", precision = 10, scale = 2)
    private BigDecimal montoDevuelto;

    @Column(name = "fecha_devolucion")
    private LocalDate fechaDevolucion;

    @Column(name = "constancia_url", length = 300)
    private String constanciaUrl;

    @Column(name = "estado", length = 20, nullable = false)
    private String estado = "ABIERTO"; // ABIERTO, CERRADO

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @ManyToOne
    @JoinColumn(name = "id_cerrado_por")
    private Users cerradoPor;

    public PeriodoEconomico() {
    }

    public Long getIdPeriodo() {
        return idPeriodo;
    }

    public void setIdPeriodo(Long idPeriodo) {
        this.idPeriodo = idPeriodo;
    }

    public String getMes() {
        return mes;
    }

    public void setMes(String mes) {
        this.mes = mes;
    }

    public BigDecimal getMontoRecibido() {
        return montoRecibido;
    }

    public void setMontoRecibido(BigDecimal montoRecibido) {
        this.montoRecibido = montoRecibido;
    }

    public LocalDate getFechaRecepcion() {
        return fechaRecepcion;
    }

    public void setFechaRecepcion(LocalDate fechaRecepcion) {
        this.fechaRecepcion = fechaRecepcion;
    }

    public BigDecimal getComisionBancaria() {
        return comisionBancaria;
    }

    public void setComisionBancaria(BigDecimal comisionBancaria) {
        this.comisionBancaria = comisionBancaria;
    }

    public BigDecimal getMontoDevuelto() {
        return montoDevuelto;
    }

    public void setMontoDevuelto(BigDecimal montoDevuelto) {
        this.montoDevuelto = montoDevuelto;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }

    public void setFechaDevolucion(LocalDate fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public String getConstanciaUrl() {
        return constanciaUrl;
    }

    public void setConstanciaUrl(String constanciaUrl) {
        this.constanciaUrl = constanciaUrl;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaCierre() {
        return fechaCierre;
    }

    public void setFechaCierre(LocalDateTime fechaCierre) {
        this.fechaCierre = fechaCierre;
    }

    public Users getCerradoPor() {
        return cerradoPor;
    }

    public void setCerradoPor(Users cerradoPor) {
        this.cerradoPor = cerradoPor;
    }
}
