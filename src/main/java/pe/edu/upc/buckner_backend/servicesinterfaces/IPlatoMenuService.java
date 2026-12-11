package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.PlatoMenu;

import java.time.LocalDate;
import java.util.List;

public interface IPlatoMenuService {
    // CRUD
    List<PlatoMenu> list();
    PlatoMenu listId(int id);
    PlatoMenu insert(PlatoMenu platoMenu);
    PlatoMenu update(PlatoMenu platoMenu);
    void delete(int id);

    // Consultas propias
    List<PlatoMenu> listarPorMenu(int idMenu);
    List<PlatoMenu> listarPorFecha(LocalDate fecha);
}