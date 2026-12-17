package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.CategoriaGasto;

import java.util.List;
import java.util.Optional;

public interface ICategoriaGastoService {
    public void insert(CategoriaGasto categoriaGasto);
    public List<CategoriaGasto> list();
    public void update(CategoriaGasto categoriaGasto);
    public void delete(Long id);
    public Optional<CategoriaGasto> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<CategoriaGasto> listarActivas();
    public boolean existe(String nombre);
}
