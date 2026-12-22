package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.InventarioDetalle;
import pe.edu.upc.buckner_backend.repositories.IInventarioDetalleRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IInventarioDetalleService;

import java.util.List;
import java.util.Optional;

@Service
public class InventarioDetalleServiceImplement implements IInventarioDetalleService {

    private final IInventarioDetalleRepository idR;

    public InventarioDetalleServiceImplement(IInventarioDetalleRepository idR) {
        this.idR = idR;
    }

    @Override
    public void insert(InventarioDetalle inventarioDetalle) {
        idR.save(inventarioDetalle);
    }

    @Override
    public List<InventarioDetalle> list() {
        return idR.findAll();
    }

    @Override
    public void update(InventarioDetalle inventarioDetalle) {
        idR.save(inventarioDetalle);
    }

    @Override
    public void delete(Long id) {
        idR.deleteById(id);
    }

    @Override
    public Optional<InventarioDetalle> listId(Long id) {
        return idR.findById(id);
    }

    @Override
    public List<InventarioDetalle> listarPorInventario(Long idInventario) {
        return idR.findByInventario_IdInventario(idInventario);
    }

    @Override
    public boolean existeProducto(Long idInventario, Long idProducto, Long idExcluido) {
        return idR.existsByInventario_IdInventarioAndProducto_IdProductoAndIdDetalleNot(idInventario, idProducto, idExcluido == null ? -1L : idExcluido);
    }
}
