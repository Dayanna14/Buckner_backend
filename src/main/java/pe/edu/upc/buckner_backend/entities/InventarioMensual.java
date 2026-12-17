package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "inventario_mensual")
public class InventarioMensual {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idInventario;

    @Column(name = "mes", length = 7, nullable = false)
    private String mes; // Formato AAAA-MM

    @Column(name = "fecha_conteo", nullable = false)
    private LocalDate fechaConteo;

    @Column(name = "estado", length = 20, nullable = false)
    private String estado; // ABIERTO, CERRADO

    @ManyToOne
    @JoinColumn(name = "id_registrado_por", nullable = false)
    private Users registradoPor;

    public InventarioMensual() {
    }

    public Long getIdInventario() {
        return idInventario;
    }

    public void setIdInventario(Long idInventario) {
        this.idInventario = idInventario;
    }

    public String getMes() {
        return mes;
    }

    public void setMes(String mes) {
        this.mes = mes;
    }

    public LocalDate getFechaConteo() {
        return fechaConteo;
    }

    public void setFechaConteo(LocalDate fechaConteo) {
        this.fechaConteo = fechaConteo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Users getRegistradoPor() {
        return registradoPor;
    }

    public void setRegistradoPor(Users registradoPor) {
        this.registradoPor = registradoPor;
    }
}
