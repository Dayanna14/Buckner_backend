package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.HistorialGasto;
import pe.edu.upc.buckner_backend.repositories.IHistorialGastoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IHistorialGastoService;

import java.util.List;
import java.util.Optional;

@Service
public class HistorialGastoServiceImplement implements IHistorialGastoService {

    private final IHistorialGastoRepository hgR;

    public HistorialGastoServiceImplement(IHistorialGastoRepository hgR) {
        this.hgR = hgR;
    }

    @Override
    public void insert(HistorialGasto historialGasto) {
        hgR.save(historialGasto);
    }

    @Override
    public List<HistorialGasto> list() {
        return hgR.findAll();
    }

    @Override
    public void update(HistorialGasto historialGasto) {
        hgR.save(historialGasto);
    }

    @Override
    public void delete(Long id) {
        hgR.deleteById(id);
    }

    @Override
    public Optional<HistorialGasto> listId(Long id) {
        return hgR.findById(id);
    }

    @Override
    public List<HistorialGasto> listarPorGasto(Long idGasto) {
        return hgR.findByGasto_IdGastoOrderByFechaAsc(idGasto);
    }
}
