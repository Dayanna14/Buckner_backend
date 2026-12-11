package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.ReporteDespensa;

import java.util.List;

public interface IReporteDespensaService {
    // CRUD
    List<ReporteDespensa> list();
    ReporteDespensa listId(int id);
    ReporteDespensa insert(ReporteDespensa reporteDespensa);
    ReporteDespensa update(ReporteDespensa reporteDespensa);
    void delete(int id);
}
