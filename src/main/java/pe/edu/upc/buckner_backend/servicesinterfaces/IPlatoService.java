package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.Plato;

import java.util.List;

public interface IPlatoService {
    // CRUD
    List<Plato> list();
    Plato listId(int id);
    Plato insert(Plato plato);
    Plato update(Plato plato);
    void delete(int id);

    // Consultas propias
    List<Plato> listarPorProteina(String tipoProteina);
}
