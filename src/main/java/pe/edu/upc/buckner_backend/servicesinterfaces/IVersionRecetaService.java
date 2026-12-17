package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.VersionReceta;

import java.util.List;
import java.util.Optional;

public interface IVersionRecetaService {
    public void insert(VersionReceta versionReceta);
    public List<VersionReceta> list();
    public void update(VersionReceta versionReceta);
    public void delete(Long id);
    public Optional<VersionReceta> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<VersionReceta> listarPorPlato(Long idPlato);
    public Optional<VersionReceta> obtenerVigente(Long idPlato);
    public boolean existeVersion(Long idPlato, Integer version, Long idExcluido);
    public void reemplazarVigentes(Long idPlato, Long idExcluido);
}
