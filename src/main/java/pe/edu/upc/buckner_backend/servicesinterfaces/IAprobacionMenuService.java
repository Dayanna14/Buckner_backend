package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.AprobacionMenu;

import java.util.List;
import java.util.Optional;

public interface IAprobacionMenuService {
    public void insert(AprobacionMenu aprobacionMenu);
    public List<AprobacionMenu> list();
    public void update(AprobacionMenu aprobacionMenu);
    public void delete(Long id);
    public Optional<AprobacionMenu> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<AprobacionMenu> listarPorMenu(Long idMenuSemanal);
}
