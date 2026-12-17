package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.DevolucionDinero;

import java.util.List;
import java.util.Optional;

public interface IDevolucionDineroService {
    public void insert(DevolucionDinero devolucionDinero);
    public List<DevolucionDinero> list();
    public void update(DevolucionDinero devolucionDinero);
    public void delete(Long id);
    public Optional<DevolucionDinero> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<DevolucionDinero> listarPorRendicion(Long idRendicion);
}
