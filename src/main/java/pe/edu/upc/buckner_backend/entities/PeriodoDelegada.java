package pe.edu.upc.buckner_backend.entities;

import java.time.LocalDateTime;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "periodo_delegada")
public class PeriodoDelegada {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPeriodo;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "estado", length = 20, nullable = false)
    private String estado; // PROPUESTA, PROGRAMADA, ACTIVA, FINALIZADA, ANTICIPADA

    @Column(name = "motivo_cambio", length = 200)
    private String motivoCambio;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Users user;

    @Column(name = "fecha_fin_efectiva")
    private LocalDate fechaFinEfectiva; // Finalización real

    @ManyToOne
    @JoinColumn(name = "id_registrado_por", nullable = true)
    private Users registradoPor; // Administradora que registró

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;


    public PeriodoDelegada() {
    }

    public PeriodoDelegada(Long idPeriodo, LocalDate fechaInicio, LocalDate fechaFin, String estado, String motivoCambio, Users user) {
        this.idPeriodo = idPeriodo;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estado = estado;
        this.motivoCambio = motivoCambio;
        this.user = user;
    }

    public Long getIdPeriodo() {
        return idPeriodo;
    }

    public void setIdPeriodo(Long idPeriodo) {
        this.idPeriodo = idPeriodo;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getMotivoCambio() {
        return motivoCambio;
    }

    public void setMotivoCambio(String motivoCambio) {
        this.motivoCambio = motivoCambio;
    }

    public Users getUser() {
        return user;
    }

    public void setUser(Users user) {
        this.user = user;
    }

    public LocalDate getFechaFinEfectiva() {
        return fechaFinEfectiva;
    }

    public void setFechaFinEfectiva(LocalDate fechaFinEfectiva) {
        this.fechaFinEfectiva = fechaFinEfectiva;
    }

    public Users getRegistradoPor() {
        return registradoPor;
    }

    public void setRegistradoPor(Users registradoPor) {
        this.registradoPor = registradoPor;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}
