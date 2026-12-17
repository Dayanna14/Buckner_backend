package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.InventarioDetalle;
import pe.edu.upc.buckner_backend.repositories.IInventarioDetalleRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IInventarioDetalleService;

import java.util.List;
import java.util.Optional;

@Service
public class InventarioDetalleServiceImplement implements IInventarioDetalleService {

    private final IInventarioDetalleRepository rR;

    public InventarioDetalleServiceImplement(IInventarioDetalleRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(InventarioDetalle inventarioDetalle) {
        rR.save(inventarioDetalle);
    }

    @Override
    public List<InventarioDetalle> list() {
        return rR.findAll();
    }

    @Override
    public void update(InventarioDetalle inventarioDetalle) {
        rR.save(inventarioDetalle);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<InventarioDetalle> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<InventarioDetalle> listarPorInventario(Long idInventario) {
        return rR.findByInventario_IdInventario(idInventario);
    }
}
