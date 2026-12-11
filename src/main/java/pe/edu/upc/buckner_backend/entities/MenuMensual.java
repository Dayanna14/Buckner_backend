package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "menu_mensual")
public class MenuMensual {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_menu")
    private int idMenu;

    @Column(name = "mes", nullable = false, unique = true)
    private LocalDate mes;

    @ManyToOne
    @JoinColumn(name = "id_delegada")
    private Users delegada;

    @Column(name = "fecha_publicacion")
    private LocalDate fechaPublicacion;

    @Column(name = "publicado_automatico", nullable = false)
    private Boolean publicadoAutomatico;

    public MenuMensual() {
    }

    public MenuMensual(int idMenu, LocalDate mes, Users delegada, LocalDate fechaPublicacion, Boolean publicadoAutomatico) {
        this.idMenu = idMenu;
        this.mes = mes;
        this.delegada = delegada;
        this.fechaPublicacion = fechaPublicacion;
        this.publicadoAutomatico = publicadoAutomatico;
    }

    public int getIdMenu() {
        return idMenu;
    }

    public void setIdMenu(int idMenu) {
        this.idMenu = idMenu;
    }

    public LocalDate getMes() {
        return mes;
    }

    public void setMes(LocalDate mes) {
        this.mes = mes;
    }

    public Users getDelegada() {
        return delegada;
    }

    public void setDelegada(Users delegada) {
        this.delegada = delegada;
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
}
