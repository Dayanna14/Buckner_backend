package pe.edu.upc.buckner_backend.dtos;

import java.util.List;
import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class TurnoDTO {
    private Long idTurno;

    @NotBlank(message = "El tipo de actividad es obligatorio.")
    private String tipoActividad;

    @NotNull(message = "La fecha programada es obligatoria.")
    private LocalDate fechaProgramada;

    @NotBlank(message = "El estado del turno es obligatorio.")
    private String estado;

    private String observaciones;

    @NotNull(message = "El id de la usuaria es obligatorio.")
    private Long idUsuario;

    private Long idZona;

    private Long idGrupoLimpieza;

    private LocalDateTime fechaGeneracion;

    private String origen;

    private String urlEvidencia;

    private LocalDateTime fechaCumplido;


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

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Long getIdZona() {
        return idZona;
    }

    public void setIdZona(Long idZona) {
        this.idZona = idZona;
    }

    public Long getIdGrupoLimpieza() {
        return idGrupoLimpieza;
    }

    public void setIdGrupoLimpieza(Long idGrupoLimpieza) {
        this.idGrupoLimpieza = idGrupoLimpieza;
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

    // Solo al cerrar la cocina: los platos que bajaron de la despensa
    private List<String> platosDescontados;

    public List<String> getPlatosDescontados() {
        return platosDescontados;
    }

    public void setPlatosDescontados(List<String> platosDescontados) {
        this.platosDescontados = platosDescontados;
    }
}
