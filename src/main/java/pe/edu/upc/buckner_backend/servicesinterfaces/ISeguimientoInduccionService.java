package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.SeguimientoInduccion;

import java.util.List;
import java.util.Optional;

public interface ISeguimientoInduccionService {
    public void insert(SeguimientoInduccion seguimientoInduccion);
    public List<SeguimientoInduccion> list();
    public void update(SeguimientoInduccion seguimientoInduccion);
    public void delete(Long id);
    public Optional<SeguimientoInduccion> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<SeguimientoInduccion> listarPorUsuario(Long idUsuario);
}
