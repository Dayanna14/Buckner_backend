package pe.edu.upc.buckner_backend.servicesinterfaces;

import java.time.LocalDate;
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

    public List<Object[]> mayorConsumo(LocalDate inicio, LocalDate fin);

    public boolean existeConNota(String nota);

    public List<Object[]> gastadoDesde(LocalDate desde);
}
