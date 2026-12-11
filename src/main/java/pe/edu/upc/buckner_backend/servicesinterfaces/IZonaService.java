package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.Zona;

import java.util.List;

public interface IZonaService {
    // CRUD
    List<Zona> list();
    Zona listId(int id);
    Zona insert(Zona zona);
    Zona update(Zona zona);
    void delete(int id);

    // Consultas propias
    List<Zona> listarActivas();
}
