package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.ReporteDespensa;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IReporteDespensaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IReporteDespensaService;

import java.util.List;

@Service
public class ReporteDespensaServiceImplement implements IReporteDespensaService {
    private final IReporteDespensaRepository repo;

    public ReporteDespensaServiceImplement(IReporteDespensaRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<ReporteDespensa> list() {
        return repo.findAll();
    }

    @Override
    public ReporteDespensa listId(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReporteDespensa no encontrado: " + id));
    }

    @Override
    public ReporteDespensa insert(ReporteDespensa reporteDespensa) {
        return repo.save(reporteDespensa);
    }

    @Override
    public ReporteDespensa update(ReporteDespensa reporteDespensa) {
        listId(reporteDespensa.getIdReporte());
        return repo.save(reporteDespensa);
    }

    @Override
    public void delete(int id) {
        listId(id);
        repo.deleteById(id);
    }
}
