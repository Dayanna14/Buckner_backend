package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "users",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "username")
        }
)
public class Users implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, length = 200)
    private String password;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(name = "apodo", nullable = false, length = 30)
    private String apodo;

    @Column(name = "email", nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "fecha_ingreso", nullable = false)
    private LocalDate fechaIngreso;

    @Column(name = "fecha_egreso", nullable = true)
    private LocalDate fechaEgreso;

    @Column(name = "acepta_notificaciones", nullable = false)
    private Boolean aceptaNotificaciones = true;

    @Column(name = "acepta_correo", nullable = false)
    private Boolean aceptaCorreo = false;

    @Column(name = "induccion_completa", nullable = false)
    private Boolean induccionCompleta = false;

    @Column(name = "fecha_induccion")
    private LocalDate fechaInduccion;

    // Solo día y mes, como "MM-dd": el año no se pide ni se guarda (privacidad)
    @Column(name = "cumpleanos", length = 5)
    private String cumpleanos;

    // true cuando la contraseña es temporal (la puso ADMIN): debe cambiarla al iniciar sesión
    @Column(name = "debe_cambiar_password", nullable = false, columnDefinition = "boolean default false")
    private Boolean debeCambiarPassword = false;

    public Boolean getDebeCambiarPassword() {
        return debeCambiarPassword;
    }

    public void setDebeCambiarPassword(Boolean debeCambiarPassword) {
        this.debeCambiarPassword = debeCambiarPassword;
    }

    @OneToMany(
            mappedBy = "user",
            fetch = FetchType.EAGER,
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<Role> roles = new ArrayList<>();

    public Users() {
    }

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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public List<Role> getRoles() {
        return roles;
    }

    public void setRoles(List<Role> roles) {
        this.roles = roles;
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
    public LocalDate getFechaEgreso() {
        return fechaEgreso;
    }

    public void setFechaEgreso(LocalDate fechaEgreso) {
        this.fechaEgreso = fechaEgreso;
    }
}