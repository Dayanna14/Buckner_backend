package pe.edu.upc.buckner_backend.dtos;

import java.time.LocalDate;

public class UsersDTOList {
    private Long id;
    private String username;
    private Boolean enabled;
    private String apodo;
    private String email;
    private LocalDate fechaIngreso;
    private LocalDate fechaEgreso;
    private Boolean aceptaNotificaciones;
    private Boolean aceptaCorreo;
    private Boolean induccionCompleta;
    private LocalDate fechaInduccion;
    private String cumpleanos; // "MM-dd", sin año

    public String getCumpleanos() {
        return cumpleanos;
    }

    public void setCumpleanos(String cumpleanos) {
        this.cumpleanos = cumpleanos;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public String getApodo() {
        return apodo;
    }

    public void setApodo(String apodo) {
        this.apodo = apodo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public LocalDate getFechaEgreso() {
        return fechaEgreso;
    }

    public void setFechaEgreso(LocalDate fechaEgreso) {
        this.fechaEgreso = fechaEgreso;
    }

    public Boolean getAceptaNotificaciones() {
        return aceptaNotificaciones;
    }

    public void setAceptaNotificaciones(Boolean aceptaNotificaciones) {
        this.aceptaNotificaciones = aceptaNotificaciones;
    }

    public Boolean getAceptaCorreo() {
        return aceptaCorreo;
    }

    public void setAceptaCorreo(Boolean aceptaCorreo) {
        this.aceptaCorreo = aceptaCorreo;
    }

    public Boolean getInduccionCompleta() {
        return induccionCompleta;
    }

    public void setInduccionCompleta(Boolean induccionCompleta) {
        this.induccionCompleta = induccionCompleta;
    }

    public LocalDate getFechaInduccion() {
        return fechaInduccion;
    }

    public void setFechaInduccion(LocalDate fechaInduccion) {
        this.fechaInduccion = fechaInduccion;
    }
}
