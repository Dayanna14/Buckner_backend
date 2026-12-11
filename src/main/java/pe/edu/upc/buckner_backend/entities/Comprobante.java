package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "comprobante", uniqueConstraints = @UniqueConstraint(columnNames = {"serie", "numero"}))
public class Comprobante {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_comprobante")
    private int idComprobante;

    @ManyToOne
    @JoinColumn(name = "id_lista", nullable = false)
    private ListaCompra lista;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Users usuario;

    @Column(name = "serie", length = 10)
    private String serie;

    @Column(name = "numero", length = 15)
    private String numero;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "monto_recibido", precision = 10, scale = 2)
    private BigDecimal montoRecibido;

    @Column(name = "total", nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(name = "foto_url", length = 300)
    private String fotoUrl;

    @Column(name = "leido_por_ia", nullable = false)
    private Boolean leidoPorIa;

    @ManyToOne
    @JoinColumn(name = "id_confirmado_por")
    private Users confirmadoPor;

    @Column(name = "vuelto_recibido", nullable = false)
    private Boolean vueltoRecibido;

    public Comprobante() {
    }

    public Comprobante(int idComprobante, ListaCompra lista, String serie, Users usuario, String numero, LocalDate fecha, BigDecimal montoRecibido, BigDecimal total, String fotoUrl, Boolean leidoPorIa, Users confirmadoPor, Boolean vueltoRecibido) {
        this.idComprobante = idComprobante;
        this.lista = lista;
        this.serie = serie;
        this.usuario = usuario;
        this.numero = numero;
        this.fecha = fecha;
        this.montoRecibido = montoRecibido;
        this.total = total;
        this.fotoUrl = fotoUrl;
        this.leidoPorIa = leidoPorIa;
        this.confirmadoPor = confirmadoPor;
        this.vueltoRecibido = vueltoRecibido;
    }

    public int getIdComprobante() {
        return idComprobante;
    }

    public void setIdComprobante(int idComprobante) {
        this.idComprobante = idComprobante;
    }

    public ListaCompra getLista() {
        return lista;
    }

    public void setLista(ListaCompra lista) {
        this.lista = lista;
    }

    public Users getUsuario() {
        return usuario;
    }

    public void setUsuario(Users usuario) {
        this.usuario = usuario;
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

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public BigDecimal getMontoRecibido() {
        return montoRecibido;
    }

    public void setMontoRecibido(BigDecimal montoRecibido) {
        this.montoRecibido = montoRecibido;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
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

    public Users getConfirmadoPor() {
        return confirmadoPor;
    }

    public void setConfirmadoPor(Users confirmadoPor) {
        this.confirmadoPor = confirmadoPor;
    }

    public Boolean getVueltoRecibido() {
        return vueltoRecibido;
    }

    public void setVueltoRecibido(Boolean vueltoRecibido) {
        this.vueltoRecibido = vueltoRecibido;
    }
}
