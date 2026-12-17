package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.HistorialEntrega;
import pe.edu.upc.buckner_backend.repositories.IHistorialEntregaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IHistorialEntregaService;

import java.util.List;
import java.util.Optional;

@Service
public class HistorialEntregaServiceImplement implements IHistorialEntregaService {

    private final IHistorialEntregaRepository rR;

    public HistorialEntregaServiceImplement(IHistorialEntregaRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(HistorialEntrega historialEntrega) {
        rR.save(historialEntrega);
    }

    @Override
    public List<HistorialEntrega> list() {
        return rR.findAll();
    }

    @Override
    public void update(HistorialEntrega historialEntrega) {
        rR.save(historialEntrega);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<HistorialEntrega> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<HistorialEntrega> listarPorEntrega(Long idEntrega) {
        return rR.findByEntrega_IdEntregaOrderByFechaAsc(idEntrega);
    }
}
