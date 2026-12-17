package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.AprobacionReporte;
import pe.edu.upc.buckner_backend.repositories.IAprobacionReporteRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAprobacionReporteService;

import java.util.List;
import java.util.Optional;

@Service
public class AprobacionReporteServiceImplement implements IAprobacionReporteService {

    private final IAprobacionReporteRepository rR;

    public AprobacionReporteServiceImplement(IAprobacionReporteRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(AprobacionReporte aprobacionReporte) {
        rR.save(aprobacionReporte);
    }

    @Override
    public List<AprobacionReporte> list() {
        return rR.findAll();
    }

    @Override
    public void update(AprobacionReporte aprobacionReporte) {
        rR.save(aprobacionReporte);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<AprobacionReporte> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<AprobacionReporte> listarPorReporte(Long idReporte) {
        return rR.findByReporte_IdReporte(idReporte);
    }
}
