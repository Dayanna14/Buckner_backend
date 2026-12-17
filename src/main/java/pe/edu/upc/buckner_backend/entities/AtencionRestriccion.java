package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "atencion_restriccion")
public class AtencionRestriccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAtencion;

    @ManyToOne
    @JoinColumn(name = "id_plato_menu", nullable = false)
    private PlatoMenu platoMenu;

    @ManyToOne
    @JoinColumn(name = "id_restriccion", nullable = false)
    private RestriccionAlimentaria restriccion;

    @Column(name = "alternativa", length = 300, nullable = false)
    private String alternativa; // Cómo se atenderá la restricción (plato o ingrediente alternativo)

    @ManyToOne
    @JoinColumn(name = "id_registrado_por", nullable = false)
    private Users registradoPor;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    public AtencionRestriccion() {
    }

    public Long getIdAtencion() {
        return idAtencion;
    }

    public void setIdAtencion(Long idAtencion) {
        this.idAtencion = idAtencion;
    }

    public PlatoMenu getPlatoMenu() {
        return platoMenu;
    }

    public void setPlatoMenu(PlatoMenu platoMenu) {
        this.platoMenu = platoMenu;
    }

    public RestriccionAlimentaria getRestriccion() {
        return restriccion;
    }

    public void setRestriccion(RestriccionAlimentaria restriccion) {
        this.restriccion = restriccion;
    }

    public String getAlternativa() {
        return alternativa;
    }

    public void setAlternativa(String alternativa) {
        this.alternativa = alternativa;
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
