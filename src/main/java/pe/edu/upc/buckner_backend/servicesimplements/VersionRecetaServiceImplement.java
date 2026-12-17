package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.VersionReceta;
import pe.edu.upc.buckner_backend.repositories.IVersionRecetaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IVersionRecetaService;

import java.util.List;
import java.util.Optional;

@Service
public class VersionRecetaServiceImplement implements IVersionRecetaService {

    private final IVersionRecetaRepository rR;

    public VersionRecetaServiceImplement(IVersionRecetaRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(VersionReceta versionReceta) {
        rR.save(versionReceta);
    }

    @Override
    public List<VersionReceta> list() {
        return rR.findAll();
    }

    @Override
    public void update(VersionReceta versionReceta) {
        rR.save(versionReceta);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<VersionReceta> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<VersionReceta> listarPorPlato(Long idPlato) {
        return rR.findByPlato_IdPlatoOrderByVersionDesc(idPlato);
    }

    @Override
    public Optional<VersionReceta> obtenerVigente(Long idPlato) {
        return rR.findFirstByPlato_IdPlatoAndEstadoOrderByVersionDesc(idPlato, "VIGENTE");
    }

    @Override
    public boolean existeVersion(Long idPlato, Integer version, Long idExcluido) {
        return idExcluido == null
                ? rR.existsByPlato_IdPlatoAndVersion(idPlato, version)
                : rR.existsByPlato_IdPlatoAndVersionAndIdVersionNot(idPlato, version, idExcluido);
    }

    // Deja una sola versión VIGENTE por plato: las demás pasan a REEMPLAZADA
    @Override
    public void reemplazarVigentes(Long idPlato, Long idExcluido) {
        for (VersionReceta v : rR.findByPlato_IdPlatoAndEstado(idPlato, "VIGENTE")) {
            if (!v.getIdVersion().equals(idExcluido)) {
                v.setEstado("REEMPLAZADA");
                rR.save(v);
            }
        }
    }
}
