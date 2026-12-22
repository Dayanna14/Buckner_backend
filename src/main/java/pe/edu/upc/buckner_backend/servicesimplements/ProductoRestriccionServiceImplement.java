package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.ProductoRestriccion;
import pe.edu.upc.buckner_backend.repositories.IProductoRestriccionRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IProductoRestriccionService;

import java.util.List;
import java.util.Optional;

@Service
public class ProductoRestriccionServiceImplement implements IProductoRestriccionService {

    private final IProductoRestriccionRepository prR;

    public ProductoRestriccionServiceImplement(IProductoRestriccionRepository prR) {
        this.prR = prR;
    }

    @Override
    public void insert(ProductoRestriccion productoRestriccion) {
        prR.save(productoRestriccion);
    }

    @Override
    public List<ProductoRestriccion> list() {
        return prR.findAll();
    }

    @Override
    public void update(ProductoRestriccion productoRestriccion) {
        prR.save(productoRestriccion);
    }

    @Override
    public void delete(Long id) {
        prR.deleteById(id);
    }

    @Override
    public Optional<ProductoRestriccion> listId(Long id) {
        return prR.findById(id);
    }

    @Override
    public List<ProductoRestriccion> listarPorRestriccion(Long idRestriccion) {
        return prR.findByRestriccion_IdRestriccion(idRestriccion);
    }
}
