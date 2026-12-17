package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.Plato;

import java.util.List;
import java.util.Optional;

public interface IPlatoService {
    // CRUD
    public void insert(Plato pl);
    public List<Plato> list();
    public void delete(Long id);
    public Optional<Plato> listId(Long id);
    public void update(Plato pl);
    public List<Plato> obtenerPorProteina(String tipoProteina);
    public List<Plato> listarActivos();
    public boolean existeNombre(String nombre, Long idExcluido);
}
