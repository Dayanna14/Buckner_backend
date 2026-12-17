package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "excepcion_turno")
public class ExcepcionTurno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idExcepcion;

    @ManyToOne
    @JoinColumn(name = "id_turno", nullable = false)
    private Turno turno;

    @ManyToOne
    @JoinColumn(name = "id_sustituta", nullable = true)
    private Users sustituta;

    @Column(name = "motivo", length = 300, nullable = false)
    private String motivo;

    @Column(name = "estado", length = 20, nullable = false)
    private String estado; // PENDIENTE, APROBADA, RECHAZADA

    @ManyToOne
    @JoinColumn(name = "id_autorizado_por", nullable = true)
    private Users autorizadoPor;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    public ExcepcionTurno() {
    }

    public Long getIdExcepcion() {
        return idExcepcion;
    }

    public void setIdExcepcion(Long idExcepcion) {
        this.idExcepcion = idExcepcion;
    }

    public Turno getTurno() {
        return turno;
    }

    public void setTurno(Turno turno) {
        this.turno = turno;
    }

    public Users getSustituta() {
        return sustituta;
    }

    public void setSustituta(Users sustituta) {
        this.sustituta = sustituta;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Users getAutorizadoPor() {
        return autorizadoPor;
    }

    public void setAutorizadoPor(Users autorizadoPor) {
        this.autorizadoPor = autorizadoPor;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}
