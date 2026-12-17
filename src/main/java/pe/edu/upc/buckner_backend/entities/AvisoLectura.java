package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "aviso_lectura", uniqueConstraints = @UniqueConstraint(columnNames = {"id_aviso", "id_usuario"}))
public class AvisoLectura {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idLectura;

    @Column(name = "fecha_lectura", nullable = false)
    private LocalDateTime fechaLectura;

    @ManyToOne
    @JoinColumn(name = "id_aviso", nullable = false)
    private Aviso aviso;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Users usuario;

    public AvisoLectura() {
    }

    public AvisoLectura(Long idLectura, LocalDateTime fechaLectura, Aviso aviso, Users usuario) {
        this.idLectura = idLectura;
        this.fechaLectura = fechaLectura;
        this.aviso = aviso;
        this.usuario = usuario;
    }

    public Long getIdLectura() {
        return idLectura;
    }

    public void setIdLectura(Long idLectura) {
        this.idLectura = idLectura;
    }

    public LocalDateTime getFechaLectura() {
        return fechaLectura;
    }

    public void setFechaLectura(LocalDateTime fechaLectura) {
        this.fechaLectura = fechaLectura;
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
}