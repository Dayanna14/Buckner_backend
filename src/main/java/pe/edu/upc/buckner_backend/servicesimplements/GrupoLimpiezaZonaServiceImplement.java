package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.GrupoLimpiezaZona;
import pe.edu.upc.buckner_backend.repositories.IGrupoLimpiezaZonaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IGrupoLimpiezaZonaService;

import java.util.List;
import java.util.Optional;

@Service
public class GrupoLimpiezaZonaServiceImplement implements IGrupoLimpiezaZonaService {

    private final IGrupoLimpiezaZonaRepository glzR;

    public GrupoLimpiezaZonaServiceImplement(IGrupoLimpiezaZonaRepository glzR) {
        this.glzR = glzR;
    }

    @Override
    public void insert(GrupoLimpiezaZona grupoLimpiezaZona) {
        glzR.save(grupoLimpiezaZona);
    }

    @Override
    public List<GrupoLimpiezaZona> list() {
        return glzR.findAll();
    }

    @Override
    public void update(GrupoLimpiezaZona grupoLimpiezaZona) {
        glzR.save(grupoLimpiezaZona);
    }

    @Override
    public void delete(Long id) {
        glzR.deleteById(id);
    }

    @Override
    public Optional<GrupoLimpiezaZona> listId(Long id) {
        return glzR.findById(id);
    }

    @Override
    public List<GrupoLimpiezaZona> listarPorGrupo(Long idGrupo) {
        return glzR.findByGrupo_IdGrupo(idGrupo);
    }

    @Override
    public boolean existe(Long idGrupo, Long idZona) {
        return glzR.existsByGrupo_IdGrupoAndZona_IdZona(idGrupo, idZona);
    }

    @Override
    public boolean grupoTieneOtrasZonas(Long idGrupo, Long idExcluido) {
        return glzR.existsByGrupo_IdGrupoAndIdGrupoZonaNot(idGrupo, idExcluido == null ? -1L : idExcluido);
    }

    @Override
    public List<String> zonasNoAgrupables(Long idGrupo, Long idExcluido) {
        return glzR.zonasNoAgrupables(idGrupo, idExcluido == null ? -1L : idExcluido);
    }

    @Override
    public List<String> zonasIncompatibles(Long idGrupo, Long idZona, Long idExcluido) {
        return glzR.zonasIncompatibles(idGrupo, idZona, idExcluido == null ? -1L : idExcluido);
    }
}
