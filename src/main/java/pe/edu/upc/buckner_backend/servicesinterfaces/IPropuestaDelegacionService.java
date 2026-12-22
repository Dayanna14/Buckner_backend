package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.PropuestaDelegacion;

import java.util.List;
import java.util.Optional;

public interface IPropuestaDelegacionService {
    public void insert(PropuestaDelegacion propuesta);
    public List<PropuestaDelegacion> list();
    public void update(PropuestaDelegacion propuesta);
    public void delete(Long id);
    public Optional<PropuestaDelegacion> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<PropuestaDelegacion> listarPorEstado(String estado);
    public boolean existeEstado(String estado);
    public List<Object[]> listarElegibles();
}
