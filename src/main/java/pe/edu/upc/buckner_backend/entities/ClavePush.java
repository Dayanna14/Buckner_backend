package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// Par de claves VAPID: identifica a RedBeca ante Google, Apple, Mozilla y Microsoft al mandar avisos al celular.
// Se crea sola la primera vez. La privada nunca sale por la API.
@Entity
@Table(name = "clave_push")
public class ClavePush {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idClave;

    @Column(name = "publica", nullable = false, length = 200)
    private String publica;

    @Column(name = "privada", nullable = false, length = 400)
    private String privada;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    public ClavePush() {
    }

    public Long getIdClave() {
        return idClave;
    }

    public void setIdClave(Long idClave) {
        this.idClave = idClave;
    }

    public String getPublica() {
        return publica;
    }

    public void setPublica(String publica) {
        this.publica = publica;
    }

    public String getPrivada() {
        return privada;
    }

    public void setPrivada(String privada) {
        this.privada = privada;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
}
