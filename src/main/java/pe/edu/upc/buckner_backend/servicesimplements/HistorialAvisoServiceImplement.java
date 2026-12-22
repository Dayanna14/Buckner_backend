package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.HistorialAviso;
import pe.edu.upc.buckner_backend.repositories.IHistorialAvisoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IHistorialAvisoService;

import java.util.List;
import java.util.Optional;

@Service
public class HistorialAvisoServiceImplement implements IHistorialAvisoService {

    private final IHistorialAvisoRepository haR;

    public HistorialAvisoServiceImplement(IHistorialAvisoRepository haR) {
        this.haR = haR;
    }

    @Override
    public void insert(HistorialAviso historialAviso) {
        haR.save(historialAviso);
    }

    @Override
    public List<HistorialAviso> list() {
        return haR.findAll();
    }

    @Override
    public void update(HistorialAviso historialAviso) {
        haR.save(historialAviso);
    }

    @Override
    public void delete(Long id) {
        haR.deleteById(id);
    }

    @Override
    public Optional<HistorialAviso> listId(Long id) {
        return haR.findById(id);
    }

    @Override
    public List<HistorialAviso> listarPorAviso(Long idAviso) {
        return haR.findByAviso_IdAvisoOrderByFechaAsc(idAviso);
    }
}
