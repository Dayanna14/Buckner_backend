package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.MovimientoInventario;

import java.util.List;
import java.util.Optional;

public interface IMovimientoInventarioService {
    public void insert(MovimientoInventario movimientoInventario);
    public List<MovimientoInventario> list();
    public void update(MovimientoInventario movimientoInventario);
    public void delete(Long id);
    public Optional<MovimientoInventario> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<MovimientoInventario> listarPorProducto(Long idProducto);
}
