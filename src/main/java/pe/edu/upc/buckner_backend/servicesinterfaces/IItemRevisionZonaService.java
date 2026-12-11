package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.ItemRevisionZona;

import java.util.List;

public interface IItemRevisionZonaService {
    // CRUD
    List<ItemRevisionZona> list();
    ItemRevisionZona listId(int id);
    ItemRevisionZona insert(ItemRevisionZona itemRevisionZona);
    ItemRevisionZona update(ItemRevisionZona itemRevisionZona);
    void delete(int id);

    // Consultas propias
    List<ItemRevisionZona> listarPorZona(int idZona);
}
