package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.Aviso;

import java.util.List;

public interface IAvisoService {
    // CRUD
    List<Aviso> list();
    Aviso listId(int id);
    Aviso insert(Aviso aviso);
    Aviso update(Aviso aviso);
    void delete(int id);

    // Consultas propias
    List<Aviso> listarRecientes();
    List<Aviso> noLeidos(Long idUsuario);
}
