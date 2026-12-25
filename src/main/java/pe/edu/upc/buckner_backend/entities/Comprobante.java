package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
// Dos tiendas pueden tener la misma serie y número: lo que no se repite es tienda + tipo + serie + número
// (índice uq_comprobante_documento, en scripts/04_gastos_base.sql)
@Table(name = "comprobante")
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

    // F factura, B boleta, R recibo de Buckner, O operación bancaria, RHE recibo por honorarios
    @Column(name = "tipo", length = 3)
    private String tipo;

    // RUC a nombre de quien se emitió: sirve para avisar si no es el de Buckner
    @Column(name = "ruc_cliente", length = 11)
    private String rucCliente;

    // La administración pidió otra foto; se apaga cuando la suben
    @Column(name = "foto_observada")
    private Boolean fotoObservada;

    // La administración ya vio que la factura no está a nombre de Buckner y la dejó así
    @Column(name = "nombre_revisado")
    private Boolean nombreRevisado;

    // Su gasto se anuló: el mismo papel se puede volver a subir bien
    @Column(name = "anulado")
    private Boolean anulado;

    // Nombre de quien vendió cuando no hay RUC (mercado, banco, recibo por honorarios)
    @Column(name = "emisor_nombre", length = 150)
    private String emisorNombre;

    @ManyToOne
    @JoinColumn(name = "id_proveedor")
    private Proveedor proveedor;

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

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getRucCliente() {
        return rucCliente;
    }

    public void setRucCliente(String rucCliente) {
        this.rucCliente = rucCliente;
    }

    public String getEmisorNombre() {
        return emisorNombre;
    }

    public void setEmisorNombre(String emisorNombre) {
        this.emisorNombre = emisorNombre;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        this.proveedor = proveedor;
    }

    public Boolean getFotoObservada() {
        return fotoObservada;
    }

    public void setFotoObservada(Boolean fotoObservada) {
        this.fotoObservada = fotoObservada;
    }

    public Boolean getNombreRevisado() {
        return nombreRevisado;
    }

    public void setNombreRevisado(Boolean nombreRevisado) {
        this.nombreRevisado = nombreRevisado;
    }

    public Boolean getAnulado() {
        return anulado;
    }

    public void setAnulado(Boolean anulado) {
        this.anulado = anulado;
    }
}
