package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.ReporteMensual;

import java.util.List;
import java.util.Optional;

public interface IReporteMensualService {
    public void insert(ReporteMensual reporteMensual);
    public List<ReporteMensual> list();
    public void update(ReporteMensual reporteMensual);
    public void delete(Long id);
    public Optional<ReporteMensual> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<ReporteMensual> listarPorMes(String mes);

    public boolean mesAprobado(String mes);
}
