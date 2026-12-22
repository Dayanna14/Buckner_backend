package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.GrupoLimpiezaZona;

import java.util.List;
import java.util.Optional;

public interface IGrupoLimpiezaZonaService {
    public void insert(GrupoLimpiezaZona grupoLimpiezaZona);
    public List<GrupoLimpiezaZona> list();
    public void update(GrupoLimpiezaZona grupoLimpiezaZona);
    public void delete(Long id);
    public Optional<GrupoLimpiezaZona> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<GrupoLimpiezaZona> listarPorGrupo(Long idGrupo);
    public boolean existe(Long idGrupo, Long idZona);

    public boolean grupoTieneOtrasZonas(Long idGrupo, Long idExcluido);
    public List<String> zonasNoAgrupables(Long idGrupo, Long idExcluido);
    public List<String> zonasIncompatibles(Long idGrupo, Long idZona, Long idExcluido);
}
