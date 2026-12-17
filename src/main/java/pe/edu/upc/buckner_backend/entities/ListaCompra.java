package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "lista_compra")
public class ListaCompra {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idLista;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "tipo", length = 30, nullable = false)
    private String tipo; // Ej: "SEMANAL", "EMERGENCIA", "REPOSICION"

    @Column(name = "cerrada", nullable = false)
    private Boolean cerrada;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Users usuario;

    public ListaCompra() {
    }

    public ListaCompra(Long idLista, LocalDate fecha, String tipo, Boolean cerrada, Users usuario) {
        this.idLista = idLista;
        this.fecha = fecha;
        this.tipo = tipo;
        this.cerrada = cerrada;
        this.usuario = usuario;
    }

    public Long getIdLista() {
        return idLista;
    }

    public void setIdLista(Long idLista) {
        this.idLista = idLista;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Boolean getCerrada() {
        return cerrada;
    }

    public void setCerrada(Boolean cerrada) {
        this.cerrada = cerrada;
    }

    public Users getUsuario() {
        return usuario;
    }

    public void setUsuario(Users usuario) {
        this.usuario = usuario;
    }
}
