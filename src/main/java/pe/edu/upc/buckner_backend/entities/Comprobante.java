package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "comprobante", uniqueConstraints = @UniqueConstraint(columnNames = {"serie", "numero"}))
public class Comprobante {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idComprobante;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "serie", length = 20, nullable = false)
    private String serie;

    @Column(name = "numero", length = 30, nullable = false)
    private String numero;

    @Column(name = "total", precision = 10, scale = 2, nullable = false)
    private BigDecimal total;

    @Column(name = "monto_recibido", precision = 10, scale = 2)
    private BigDecimal montoRecibido;

    @Column(name = "vuelto_recibido", precision = 10, scale = 2)
    private BigDecimal vueltoRecibido;

    @Column(name = "foto_url", length = 300)
    private String fotoUrl;

    @Column(name = "leido_por_ia", nullable = false)
    private Boolean leidoPorIa;

    @ManyToOne
    @JoinColumn(name = "id_lista")
    private ListaCompra listaCompra;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Users usuario;

    @ManyToOne
    @JoinColumn(name = "id_confirmado_por")
    private Users confirmadoPor;

    public Comprobante() {
    }

    public Comprobante(Long idComprobante, LocalDate fecha, String serie, String numero, BigDecimal total,
                       BigDecimal montoRecibido, BigDecimal vueltoRecibido, String fotoUrl, Boolean leidoPorIa,
                       ListaCompra listaCompra, Users usuario, Users confirmadoPor) {
        this.idComprobante = idComprobante;
        this.fecha = fecha;
        this.serie = serie;
        this.numero = numero;
        this.total = total;
        this.montoRecibido = montoRecibido;
        this.vueltoRecibido = vueltoRecibido;
        this.fotoUrl = fotoUrl;
        this.leidoPorIa = leidoPorIa;
        this.listaCompra = listaCompra;
        this.usuario = usuario;
        this.confirmadoPor = confirmadoPor;
    }

    public Long getIdComprobante() {
        return idComprobante;
    }

    public void setIdComprobante(Long idComprobante) {
        this.idComprobante = idComprobante;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getSerie() {
        return serie;
    }

    public void setSerie(String serie) {
        this.serie = serie;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public BigDecimal getMontoRecibido() {
        return montoRecibido;
    }

    public void setMontoRecibido(BigDecimal montoRecibido) {
        this.montoRecibido = montoRecibido;
    }

    public BigDecimal getVueltoRecibido() {
        return vueltoRecibido;
    }

    public void setVueltoRecibido(BigDecimal vueltoRecibido) {
        this.vueltoRecibido = vueltoRecibido;
    }

    public String getFotoUrl() {
        return fotoUrl;
    }

    public void setFotoUrl(String fotoUrl) {
        this.fotoUrl = fotoUrl;
    }

    public Boolean getLeidoPorIa() {
        return leidoPorIa;
    }

    public void setLeidoPorIa(Boolean leidoPorIa) {
        this.leidoPorIa = leidoPorIa;
    }

    public ListaCompra getListaCompra() {
        return listaCompra;
    }

    public void setListaCompra(ListaCompra listaCompra) {
        this.listaCompra = listaCompra;
    }

    public Users getUsuario() {
        return usuario;
    }

    public void setUsuario(Users usuario) {
        this.usuario = usuario;
    }

    public Users getConfirmadoPor() {
        return confirmadoPor;
    }

    public void setConfirmadoPor(Users confirmadoPor) {
        this.confirmadoPor = confirmadoPor;
    }
}
