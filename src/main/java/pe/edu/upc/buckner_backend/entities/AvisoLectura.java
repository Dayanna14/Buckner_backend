package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "aviso_lectura", uniqueConstraints = @UniqueConstraint(columnNames = {"id_aviso", "id_usuario"}))
public class AvisoLectura {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lectura")
    private int idLectura;

    @ManyToOne
    @JoinColumn(name = "id_aviso", nullable = false)
    private Aviso aviso;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Users usuario;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    public AvisoLectura() {
    }

    public AvisoLectura(int idLectura, Aviso aviso, Users usuario, LocalDateTime fecha) {
        this.idLectura = idLectura;
        this.aviso = aviso;
        this.usuario = usuario;
        this.fecha = fecha;
    }

    public int getIdLectura() {
        return idLectura;
    }

    public void setIdLectura(int idLectura) {
        this.idLectura = idLectura;
    }

    public Aviso getAviso() {
        return aviso;
    }

    public void setAviso(Aviso aviso) {
        this.aviso = aviso;
    }

    public Users getUsuario() {
        return usuario;
    }

    public void setUsuario(Users usuario) {
        this.usuario = usuario;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
}
