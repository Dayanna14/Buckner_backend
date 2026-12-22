package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.RestriccionAlimentaria;

import java.util.List;
import java.util.Optional;

public interface IRestriccionAlimentariaService {
    public void insert(RestriccionAlimentaria restriccion);
    public List<RestriccionAlimentaria> list();
    public void update(RestriccionAlimentaria restriccion);
    public void delete(Long id);
    public Optional<RestriccionAlimentaria> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<RestriccionAlimentaria> listarActivasPorUsuario(Long idUsuario);
    public List<RestriccionAlimentaria> listarTodasActivas();

    public List<RestriccionAlimentaria> listarPendientesPorPlatoMenu(Long idPlatoMenu);
    public long contarPendientesPorMenu(Long idMenu);
    public List<RestriccionAlimentaria> listarConflictosPorVersion(Long idVersion);

    public List<Object[]> restriccionesPendientesPorMenu(Long idMenu);

    public boolean existePendiente(Long idPlatoMenu, Long idRestriccion);
}
