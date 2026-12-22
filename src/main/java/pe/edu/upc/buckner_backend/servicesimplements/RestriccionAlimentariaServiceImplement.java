package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.RestriccionAlimentaria;
import pe.edu.upc.buckner_backend.repositories.IRestriccionAlimentariaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IRestriccionAlimentariaService;

import java.util.List;
import java.util.Optional;

@Service
public class RestriccionAlimentariaServiceImplement implements IRestriccionAlimentariaService {

    private final IRestriccionAlimentariaRepository raR;

    public RestriccionAlimentariaServiceImplement(IRestriccionAlimentariaRepository raR) {
        this.raR = raR;
    }

    @Override
    public void insert(RestriccionAlimentaria restriccion) {
        raR.save(restriccion);
    }

    @Override
    public List<RestriccionAlimentaria> list() {
        return raR.findAll();
    }

    @Override
    public void update(RestriccionAlimentaria restriccion) {
        raR.save(restriccion);
    }

    @Override
    public void delete(Long id) {
        raR.deleteById(id);
    }

    @Override
    public Optional<RestriccionAlimentaria> listId(Long id) {
        return raR.findById(id);
    }

    @Override
    public List<RestriccionAlimentaria> listarActivasPorUsuario(Long idUsuario) {
        return raR.findByUser_IdAndActivaTrue(idUsuario);
    }

    @Override
    public List<RestriccionAlimentaria> listarTodasActivas() {
        return raR.findByActivaTrueAndUser_EnabledTrue();
    }

    @Override
    public List<RestriccionAlimentaria> listarPendientesPorPlatoMenu(Long idPlatoMenu) {
        return raR.listarPendientesPorPlatoMenu(idPlatoMenu);
    }

    @Override
    public long contarPendientesPorMenu(Long idMenu) {
        return raR.contarPendientesPorMenu(idMenu);
    }

    @Override
    public List<RestriccionAlimentaria> listarConflictosPorVersion(Long idVersion) {
        return raR.listarConflictosPorVersion(idVersion);
    }

    @Override
    public List<Object[]> restriccionesPendientesPorMenu(Long idMenu) {
        return raR.restriccionesPendientesPorMenu(idMenu);
    }

    @Override
    public boolean existePendiente(Long idPlatoMenu, Long idRestriccion) {
        return raR.existePendiente(idPlatoMenu, idRestriccion);
    }
}
