package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// Algo que pasa en la casa y que hoy se avisa por WhatsApp: platos sucios, cosas sin guardar, comida con dueña...
@Entity
@Table(name = "pendiente_casa")
public class PendienteCasa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPendiente;

    @Column(name = "tipo", nullable = false, length = 30)
    private String tipo; // PLATOS_SUCIOS, SIN_GUARDAR, DE_QUIEN_ES, ROPA, BASURA, OTRO, NO_TOCAR, PARA_TODAS

    @Column(name = "lugar", length = 60)
    private String lugar; // Ej.: Cocina, Refrigeradora, Tendal

    @Column(name = "mensaje", length = 300)
    private String mensaje;

    @Column(name = "url_foto", length = 500)
    private String urlFoto;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado; // ABIERTO, RESUELTO

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @ManyToOne
    @JoinColumn(name = "id_reportado_por", nullable = false)
    private Users reportadoPor;

    @ManyToOne
    @JoinColumn(name = "id_responsable")
    private Users responsable; // Quien dijo «es mío», o a quien va dirigido

    @ManyToOne
    @JoinColumn(name = "id_resuelto_por")
    private Users resueltoPor;

    @Column(name = "fecha_resuelto")
    private LocalDateTime fechaResuelto;

    @Column(name = "ultimo_aviso")
    private LocalDateTime ultimoAviso; // Último recordatorio a la responsable

    @Column(name = "escalado")
    private Boolean escalado; // Ya se avisó a la delegada y a la administración

    public PendienteCasa() {
    }

    public Long getIdPendiente() {
        return idPendiente;
    }

    public void setIdPendiente(Long idPendiente) {
        this.idPendiente = idPendiente;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getUrlFoto() {
        return urlFoto;
    }

    public void setUrlFoto(String urlFoto) {
        this.urlFoto = urlFoto;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public Users getReportadoPor() {
        return reportadoPor;
    }

    public void setReportadoPor(Users reportadoPor) {
        this.reportadoPor = reportadoPor;
    }

    public Users getResponsable() {
        return responsable;
    }

    public void setResponsable(Users responsable) {
        this.responsable = responsable;
    }

    public Users getResueltoPor() {
        return resueltoPor;
    }

    public void setResueltoPor(Users resueltoPor) {
        this.resueltoPor = resueltoPor;
    }

    public LocalDateTime getFechaResuelto() {
        return fechaResuelto;
    }

    public void setFechaResuelto(LocalDateTime fechaResuelto) {
        this.fechaResuelto = fechaResuelto;
    }

    public LocalDateTime getUltimoAviso() {
        return ultimoAviso;
    }

    public void setUltimoAviso(LocalDateTime ultimoAviso) {
        this.ultimoAviso = ultimoAviso;
    }

    public Boolean getEscalado() {
        return escalado;
    }

    public void setEscalado(Boolean escalado) {
        this.escalado = escalado;
    }
}
