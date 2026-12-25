package pe.edu.upc.buckner_backend.servicesimplements;

import java.time.LocalDate;
import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.MovimientoInventario;
import pe.edu.upc.buckner_backend.repositories.IMovimientoInventarioRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IMovimientoInventarioService;

import java.util.List;
import java.util.Optional;

@Service
public class MovimientoInventarioServiceImplement implements IMovimientoInventarioService {

    private final IMovimientoInventarioRepository miR;

    public MovimientoInventarioServiceImplement(IMovimientoInventarioRepository miR) {
        this.miR = miR;
    }

    @Override
    public void insert(MovimientoInventario movimientoInventario) {
        miR.save(movimientoInventario);
    }

    @Override
    public List<MovimientoInventario> list() {
        return miR.findAll();
    }

    @Override
    public void update(MovimientoInventario movimientoInventario) {
        miR.save(movimientoInventario);
    }

    @Override
    public void delete(Long id) {
        miR.deleteById(id);
    }

    @Override
    public Optional<MovimientoInventario> listId(Long id) {
        return miR.findById(id);
    }

    @Override
    public List<MovimientoInventario> listarPorProducto(Long idProducto) {
        return miR.findByProducto_IdProductoOrderByFechaDesc(idProducto);
    }

    @Override
    public List<Object[]> mayorConsumo(LocalDate inicio, LocalDate fin) {
        return miR.mayorConsumo(inicio, fin);
    }

    @Override
    public boolean existeConNota(String nota) {
        return miR.existsByObservacionStartingWith(nota);
    }

    @Override
    public List<Object[]> gastadoDesde(LocalDate desde) {
        return miR.gastadoDesde(desde);
    }
}
