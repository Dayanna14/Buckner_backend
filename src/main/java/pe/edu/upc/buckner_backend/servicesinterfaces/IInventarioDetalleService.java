package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.InventarioDetalle;

import java.util.List;
import java.util.Optional;

public interface IInventarioDetalleService {
    public void insert(InventarioDetalle inventarioDetalle);
    public List<InventarioDetalle> list();
    public void update(InventarioDetalle inventarioDetalle);
    public void delete(Long id);
    public Optional<InventarioDetalle> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<InventarioDetalle> listarPorInventario(Long idInventario);

    public boolean existeProducto(Long idInventario, Long idProducto, Long idExcluido);
}
