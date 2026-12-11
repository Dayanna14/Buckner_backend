package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.AvisoLectura;

import java.util.List;

public interface IAvisoLecturaService {
    // CRUD
    List<AvisoLectura> list();
    AvisoLectura listId(int id);
    AvisoLectura insert(AvisoLectura avisoLectura);
    AvisoLectura update(AvisoLectura avisoLectura);
    void delete(int id);

    // Consultas propias
    long contarLecturas(int idAviso);
    boolean yaLeyo(int idAviso, Long idUsuario);
}
