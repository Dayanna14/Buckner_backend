package pe.edu.upc.buckner_backend.entities;

import java.time.LocalDateTime;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "turno")
public class Turno {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTurno;

    @Column(name = "tipo_actividad", nullable = false, length = 30)
    private String tipoActividad;

    @Column(name = "fecha_programada", nullable = false)
    private LocalDate fechaProgramada;

    @Column(name = "estado", nullable = false, length = 30)
    private String estado;

    @Column(name = "observaciones", length = 255)
    private String observaciones;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Users user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_zona", nullable = true)
    private Zona zona;

    @OneToMany(mappedBy = "turno", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<EntregaLimpieza> entregas;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_grupo_limpieza", nullable = true)
    private GrupoLimpieza grupoLimpieza;

    @Column(name = "fecha_generacion")
    private LocalDateTime fechaGeneracion;

    @Column(name = "origen", length = 15)
    private String origen; // MANUAL o AUTOMATICO

    // Fotos de que se cumplió (cocina limpia al terminar el día). Varios links separados por espacio
    @Column(name = "url_evidencia", length = 1000)
    private String urlEvidencia;

    @Column(name = "fecha_cumplido")
    private LocalDateTime fechaCumplido;


    public Turno() {
    }

    public Turno(Long idTurno, String tipoActividad, LocalDate fechaProgramada, String estado, String observaciones, Users user, Zona zona) {
        this.idTurno = idTurno;
        this.tipoActividad = tipoActividad;
        this.fechaProgramada = fechaProgramada;
        this.estado = estado;
        this.observaciones = observaciones;
        this.user = user;
        this.zona = zona;
    }

    public Long getIdTurno() {
        return idTurno;
    }

    public void setIdTurno(Long idTurno) {
        this.idTurno = idTurno;
    }

    public String getTipoActividad() {
        return tipoActividad;
    }

    public void setTipoActividad(String tipoActividad) {
        this.tipoActividad = tipoActividad;
    }

    public LocalDate getFechaProgramada() {
        return fechaProgramada;
    }

    public void setFechaProgramada(LocalDate fechaProgramada) {
        this.fechaProgramada = fechaProgramada;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public Users getUser() {
        return user;
    }

    public void setUser(Users user) {
        this.user = user;
    }

    public Zona getZona() {
        return zona;
    }

    public void setZona(Zona zona) {
        this.zona = zona;
    }

    public List<EntregaLimpieza> getEntregas() {
        return entregas;
    }

    public void setEntregas(List<EntregaLimpieza> entregas) {
        this.entregas = entregas;
    }

    public GrupoLimpieza getGrupoLimpieza() {
        return grupoLimpieza;
    }

    public void setGrupoLimpieza(GrupoLimpieza grupoLimpieza) {
        this.grupoLimpieza = grupoLimpieza;
    }

    public LocalDateTime getFechaGeneracion() {
        return fechaGeneracion;
    }

    public void setFechaGeneracion(LocalDateTime fechaGeneracion) {
        this.fechaGeneracion = fechaGeneracion;
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        this.origen = origen;
    }

    public String getUrlEvidencia() {
        return urlEvidencia;
    }

    public void setUrlEvidencia(String urlEvidencia) {
        this.urlEvidencia = urlEvidencia;
    }

    public LocalDateTime getFechaCumplido() {
        return fechaCumplido;
    }

    public void setFechaCumplido(LocalDateTime fechaCumplido) {
        this.fechaCumplido = fechaCumplido;
    }
}
