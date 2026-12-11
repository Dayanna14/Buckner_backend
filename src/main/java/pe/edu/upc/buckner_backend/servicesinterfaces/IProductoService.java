package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.Producto;

import java.util.List;

public interface IProductoService {
    // CRUD
    List<Producto> list();
    Producto listId(int id);
    Producto insert(Producto producto);
    Producto update(Producto producto);
    void delete(int id);

    // Consultas propias
    Producto buscarPorCodigoBarras(String codigoBarras);
    List<Producto> porAcabarse();
}
