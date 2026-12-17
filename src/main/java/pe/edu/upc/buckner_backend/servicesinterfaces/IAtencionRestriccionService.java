package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.AtencionRestriccion;

import java.util.List;
import java.util.Optional;

public interface IAtencionRestriccionService {
    public void insert(AtencionRestriccion atencionRestriccion);
    public List<AtencionRestriccion> list();
    public void update(AtencionRestriccion atencionRestriccion);
    public void delete(Long id);
    public Optional<AtencionRestriccion> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<AtencionRestriccion> listarPorPlatoMenu(Long idPlatoMenu);
    public boolean existe(Long idPlatoMenu, Long idRestriccion);
}
