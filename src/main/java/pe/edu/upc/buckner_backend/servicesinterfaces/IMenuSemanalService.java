package pe.edu.upc.buckner_backend.servicesinterfaces;

import java.time.LocalDate;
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

    public boolean existeCruce(LocalDate inicio, LocalDate fin, Long idExcluido);

    public List<MenuSemanal> buscar(String mes, String plato);
}
