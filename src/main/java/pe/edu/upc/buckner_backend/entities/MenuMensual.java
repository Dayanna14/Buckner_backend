package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "menu_mensual")
public class MenuMensual {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMenu;

    @Column(name = "mes", length = 20, nullable = false)
    private String mes; // Ej: "2026-12" o "Diciembre 2026"

    @Column(name = "fecha_publicacion", nullable = false)
    private LocalDate fechaPublicacion;

    @Column(name = "publicado_automatico", nullable = false)
    private Boolean publicadoAutomatico;

    @ManyToOne
    @JoinColumn(name = "id_delegada", nullable = false)
    private Users delegada;

    public MenuMensual() {
    }

    public MenuMensual(Long idMenu, String mes, LocalDate fechaPublicacion, Boolean publicadoAutomatico, Users delegada) {
        this.idMenu = idMenu;
        this.mes = mes;
        this.fechaPublicacion = fechaPublicacion;
        this.publicadoAutomatico = publicadoAutomatico;
        this.delegada = delegada;
    }

    public Long getIdMenu() {
        return idMenu;
    }

    public void setIdMenu(Long idMenu) {
        this.idMenu = idMenu;
    }

    public String getMes() {
        return mes;
    }

    public void setMes(String mes) {
        this.mes = mes;
    }

    public LocalDate getFechaPublicacion() {
        return fechaPublicacion;
    }

    public void setFechaPublicacion(LocalDate fechaPublicacion) {
        this.fechaPublicacion = fechaPublicacion;
    }

    public Boolean getPublicadoAutomatico() {
        return publicadoAutomatico;
    }

    public void setPublicadoAutomatico(Boolean publicadoAutomatico) {
        this.publicadoAutomatico = publicadoAutomatico;
    }

    public Users getDelegada() {
        return delegada;
    }

    public void setDelegada(Users delegada) {
        this.delegada = delegada;
    }
}
