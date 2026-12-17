package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.ReporteDespensa;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IReporteDespensaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IReporteDespensaService;

import java.util.List;
import java.util.Optional;

@Service
public class ReporteDespensaServiceImplement implements IReporteDespensaService {
    private final IReporteDespensaRepository rdR;

    public ReporteDespensaServiceImplement(IReporteDespensaRepository rdR) {
        this.rdR = rdR;
    }

    @Override
    public void insert(ReporteDespensa rd) {
        rdR.save(rd);
    }

    @Override
    public List<ReporteDespensa> list() {
        return rdR.findAll();
    }

    @Override
    public void delete(Long id) {
        rdR.deleteById(id);
    }

    @Override
    public Optional<ReporteDespensa> listId(Long id) {
        return rdR.findById(id);
    }

    @Override
    public void update(ReporteDespensa rd) {
        rdR.save(rd);
    }

    @Override
    public List<ReporteDespensa> listarPorTipo(String tipo) {
        return rdR.findByTipoIgnoreCase(tipo);
    }
}
