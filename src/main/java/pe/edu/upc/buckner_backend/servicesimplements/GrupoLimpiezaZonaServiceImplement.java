package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.GrupoLimpiezaZona;
import pe.edu.upc.buckner_backend.repositories.IGrupoLimpiezaZonaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IGrupoLimpiezaZonaService;

import java.util.List;
import java.util.Optional;

@Service
public class GrupoLimpiezaZonaServiceImplement implements IGrupoLimpiezaZonaService {

    private final IGrupoLimpiezaZonaRepository rR;

    public GrupoLimpiezaZonaServiceImplement(IGrupoLimpiezaZonaRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(GrupoLimpiezaZona grupoLimpiezaZona) {
        rR.save(grupoLimpiezaZona);
    }

    @Override
    public List<GrupoLimpiezaZona> list() {
        return rR.findAll();
    }

    @Override
    public void update(GrupoLimpiezaZona grupoLimpiezaZona) {
        rR.save(grupoLimpiezaZona);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<GrupoLimpiezaZona> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<GrupoLimpiezaZona> listarPorGrupo(Long idGrupo) {
        return rR.findByGrupo_IdGrupo(idGrupo);
    }

    @Override
    public boolean existe(Long idGrupo, Long idZona) {
        return rR.existsByGrupo_IdGrupoAndZona_IdZona(idGrupo, idZona);
    }
}
