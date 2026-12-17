package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.ProductoRestriccion;
import pe.edu.upc.buckner_backend.repositories.IProductoRestriccionRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IProductoRestriccionService;

import java.util.List;
import java.util.Optional;

@Service
public class ProductoRestriccionServiceImplement implements IProductoRestriccionService {

    private final IProductoRestriccionRepository rR;

    public ProductoRestriccionServiceImplement(IProductoRestriccionRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(ProductoRestriccion productoRestriccion) {
        rR.save(productoRestriccion);
    }

    @Override
    public List<ProductoRestriccion> list() {
        return rR.findAll();
    }

    @Override
    public void update(ProductoRestriccion productoRestriccion) {
        rR.save(productoRestriccion);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<ProductoRestriccion> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<ProductoRestriccion> listarPorRestriccion(Long idRestriccion) {
        return rR.findByRestriccion_IdRestriccion(idRestriccion);
    }
}
