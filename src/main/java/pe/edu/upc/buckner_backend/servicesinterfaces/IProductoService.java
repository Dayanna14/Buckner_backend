package pe.edu.upc.buckner_backend.servicesinterfaces;

import java.time.LocalDate;
import pe.edu.upc.buckner_backend.entities.Producto;

import java.util.List;
import java.util.Optional;

public interface IProductoService {
    // CRUD
    public void insert(Producto p);
    public List<Producto> list();
    public void delete(Long id);
    public Optional<Producto> listId(Long id);
    public void update(Producto p);
    public List<Producto> obtenerPorCategoria(String categoria);
    public boolean existeNombre(String nombre, Long idExcluido);

    public List<Object[]> listarParaReposicion();
}
