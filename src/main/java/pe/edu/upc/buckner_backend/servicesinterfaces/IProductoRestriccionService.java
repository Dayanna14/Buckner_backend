package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.ProductoRestriccion;

import java.util.List;
import java.util.Optional;

public interface IProductoRestriccionService {
    public void insert(ProductoRestriccion productoRestriccion);
    public List<ProductoRestriccion> list();
    public void update(ProductoRestriccion productoRestriccion);
    public void delete(Long id);
    public Optional<ProductoRestriccion> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<ProductoRestriccion> listarPorRestriccion(Long idRestriccion);
}
