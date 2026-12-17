package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.MovimientoInventario;
import pe.edu.upc.buckner_backend.repositories.IMovimientoInventarioRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IMovimientoInventarioService;

import java.util.List;
import java.util.Optional;

@Service
public class MovimientoInventarioServiceImplement implements IMovimientoInventarioService {

    private final IMovimientoInventarioRepository rR;

    public MovimientoInventarioServiceImplement(IMovimientoInventarioRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(MovimientoInventario movimientoInventario) {
        rR.save(movimientoInventario);
    }

    @Override
    public List<MovimientoInventario> list() {
        return rR.findAll();
    }

    @Override
    public void update(MovimientoInventario movimientoInventario) {
        rR.save(movimientoInventario);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<MovimientoInventario> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<MovimientoInventario> listarPorProducto(Long idProducto) {
        return rR.findByProducto_IdProductoOrderByFechaDesc(idProducto);
    }
}
