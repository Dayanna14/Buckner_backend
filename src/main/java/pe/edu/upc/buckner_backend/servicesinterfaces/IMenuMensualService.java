package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.MenuMensual;

import java.time.LocalDate;
import java.util.List;

public interface IMenuMensualService {
    // CRUD
    List<MenuMensual> list();
    MenuMensual listId(int id);
    MenuMensual insert(MenuMensual menuMensual);
    MenuMensual update(MenuMensual menuMensual);
    void delete(int id);

    // Consultas propias
    MenuMensual buscarPorMes(LocalDate mes);
}
