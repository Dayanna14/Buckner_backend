package pe.edu.upc.buckner_backend.entities;

import jakarta.persistence.*;


@Entity
@Table(name = "grupo_limpieza_zona")
public class GrupoLimpiezaZona {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idGrupoZona;

    @ManyToOne
    @JoinColumn(name = "id_grupo", nullable = false)
    private GrupoLimpieza grupo;

    @ManyToOne
    @JoinColumn(name = "id_zona", nullable = false)
    private Zona zona;

    public GrupoLimpiezaZona() {
    }

    public Long getIdGrupoZona() {
        return idGrupoZona;
    }

    public void setIdGrupoZona(Long idGrupoZona) {
        this.idGrupoZona = idGrupoZona;
    }

    public GrupoLimpieza getGrupo() {
        return grupo;
    }

    public void setGrupo(GrupoLimpieza grupo) {
        this.grupo = grupo;
    }

    public Zona getZona() {
        return zona;
    }

    public void setZona(Zona zona) {
        this.zona = zona;
    }
}
