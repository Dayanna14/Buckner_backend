package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.ReporteDespensa;

import java.util.List;
import java.util.Optional;

public interface IReporteDespensaService {
    public void insert(ReporteDespensa rd);
    public List<ReporteDespensa> list();
    public void delete(Long id);
    public Optional<ReporteDespensa> listId(Long id);
    public void update(ReporteDespensa rd);
    public List<ReporteDespensa> listarPorTipo(String tipo);
}