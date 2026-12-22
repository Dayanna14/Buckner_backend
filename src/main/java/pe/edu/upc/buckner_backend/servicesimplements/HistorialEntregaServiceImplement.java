package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.HistorialEntrega;
import pe.edu.upc.buckner_backend.repositories.IHistorialEntregaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IHistorialEntregaService;

import java.util.List;
import java.util.Optional;

@Service
public class HistorialEntregaServiceImplement implements IHistorialEntregaService {

    private final IHistorialEntregaRepository heR;

    public HistorialEntregaServiceImplement(IHistorialEntregaRepository heR) {
        this.heR = heR;
    }

    @Override
    public void insert(HistorialEntrega historialEntrega) {
        heR.save(historialEntrega);
    }

    @Override
    public List<HistorialEntrega> list() {
        return heR.findAll();
    }

    @Override
    public void update(HistorialEntrega historialEntrega) {
        heR.save(historialEntrega);
    }

    @Override
    public void delete(Long id) {
        heR.deleteById(id);
    }

    @Override
    public Optional<HistorialEntrega> listId(Long id) {
        return heR.findById(id);
    }

    @Override
    public List<HistorialEntrega> listarPorEntrega(Long idEntrega) {
        return heR.findByEntrega_IdEntregaOrderByFechaAsc(idEntrega);
    }
}
