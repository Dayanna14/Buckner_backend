package pe.edu.upc.buckner_backend.servicesimplements;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Producto;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IProductoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IProductoService;

import java.util.List;
import java.util.Optional;

@Service
public class ProductoServiceImplement implements IProductoService {
    private final IProductoRepository pR;

    public ProductoServiceImplement(IProductoRepository pR) {
        this.pR = pR;
    }

    @Override
    public void insert(Producto p) {
        pR.save(p);
    }

    @Override
    public List<Producto> list() {
        return pR.findAll();
    }

    @Override
    public void delete(Long id) {
        pR.deleteById(id);
    }

    @Override
    public Optional<Producto> listId(Long id) {
        return pR.findById(id);
    }

    @Override
    public void update(Producto p) {
        pR.save(p);
    }

    @Override
    public List<Producto> obtenerPorCategoria(String categoria) {
        return pR.findByCategoriaIgnoreCase(categoria);
    }

    @Override
    public boolean existeNombre(String nombre, Long idExcluido) {
        return idExcluido == null
                ? pR.existsByNombreIgnoreCase(nombre)
                : pR.existsByNombreIgnoreCaseAndIdProductoNot(nombre, idExcluido);
    }

    @Override
    public List<Object[]> listarParaReposicion() {
        return pR.listarParaReposicion();
    }
}
