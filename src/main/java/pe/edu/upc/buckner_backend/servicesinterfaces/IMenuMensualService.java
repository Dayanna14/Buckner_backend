package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.MenuMensual;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IMenuMensualService {
    // CRUD
    public void insert(MenuMensual menu);
    public List<MenuMensual> list();
    public void delete(Long id);
    public Optional<MenuMensual> listId(Long id);
    public void update(MenuMensual menu);
    public List<MenuMensual> obtenerPorMes(String mes);
}
