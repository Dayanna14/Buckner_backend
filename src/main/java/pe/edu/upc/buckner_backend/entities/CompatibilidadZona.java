package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;


@Entity
@Table(name = "compatibilidad_zona")
public class CompatibilidadZona {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCompatibilidad;

    @ManyToOne
    @JoinColumn(name = "id_zona_origen", nullable = false)
    private Zona zonaOrigen;

    @ManyToOne
    @JoinColumn(name = "id_zona_destino", nullable = false)
    private Zona zonaDestino;

    @Column(name = "permitida", nullable = false)
    private Boolean permitida;

    public CompatibilidadZona() {
    }

    public Long getIdCompatibilidad() {
        return idCompatibilidad;
    }

    public void setIdCompatibilidad(Long idCompatibilidad) {
        this.idCompatibilidad = idCompatibilidad;
    }

    public Zona getZonaOrigen() {
        return zonaOrigen;
    }

    public void setZonaOrigen(Zona zonaOrigen) {
        this.zonaOrigen = zonaOrigen;
    }

    public Zona getZonaDestino() {
        return zonaDestino;
    }

    public void setZonaDestino(Zona zonaDestino) {
        this.zonaDestino = zonaDestino;
    }

    public Boolean getPermitida() {
        return permitida;
    }

    public void setPermitida(Boolean permitida) {
        this.permitida = permitida;
    }
}
