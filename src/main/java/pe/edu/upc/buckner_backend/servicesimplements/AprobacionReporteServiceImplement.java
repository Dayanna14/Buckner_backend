package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.AprobacionReporte;
import pe.edu.upc.buckner_backend.repositories.IAprobacionReporteRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAprobacionReporteService;

import java.util.List;
import java.util.Optional;

@Service
public class AprobacionReporteServiceImplement implements IAprobacionReporteService {

    private final IAprobacionReporteRepository arR;

    public AprobacionReporteServiceImplement(IAprobacionReporteRepository arR) {
        this.arR = arR;
    }

    @Override
    public void insert(AprobacionReporte aprobacionReporte) {
        arR.save(aprobacionReporte);
    }

    @Override
    public List<AprobacionReporte> list() {
        return arR.findAll();
    }

    @Override
    public void update(AprobacionReporte aprobacionReporte) {
        arR.save(aprobacionReporte);
    }

    @Override
    public void delete(Long id) {
        arR.deleteById(id);
    }

    @Override
    public Optional<AprobacionReporte> listId(Long id) {
        return arR.findById(id);
    }

    @Override
    public List<AprobacionReporte> listarPorReporte(Long idReporte) {
        return arR.findByReporte_IdReporte(idReporte);
    }
}
