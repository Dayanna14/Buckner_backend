package pe.edu.upc.buckner_backend.servicesimplements;


import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Producto;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IProductoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IProductoService;

import java.util.List;

@Service
public class ProductoServiceImplement implements IProductoService {
    private final IProductoRepository repo;

    public ProductoServiceImplement(IProductoRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Producto> list() {
        return repo.findAll();
    }

    @Override
    public Producto listId(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + id));
    }

    @Override
    public Producto insert(Producto producto) {
        return repo.save(producto);
    }

    @Override
    public Producto update(Producto producto) {
        listId(producto.getIdProducto());
        return repo.save(producto);
    }

    @Override
    public void delete(int id) {
        listId(id);
        repo.deleteById(id);
    }

    @Override
    public Producto buscarPorCodigoBarras(String codigoBarras) {
        return repo.findByCodigoBarras(codigoBarras)
                .orElseThrow(() -> new ResourceNotFoundException("No hay producto con el código " + codigoBarras));
    }

    @Override
    public List<Producto> porAcabarse() {
        return repo.porAcabarse();
    }
}
