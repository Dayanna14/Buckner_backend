package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.MenuSemanal;

import java.util.List;
import java.util.Optional;

public interface IMenuSemanalService {
    public void insert(MenuSemanal menuSemanal);
    public List<MenuSemanal> list();
    public void update(MenuSemanal menuSemanal);
    public void delete(Long id);
    public Optional<MenuSemanal> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<MenuSemanal> listarPorEstado(String estado);
}
