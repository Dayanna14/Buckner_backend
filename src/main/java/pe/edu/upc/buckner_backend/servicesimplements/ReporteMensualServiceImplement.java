package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.ReporteMensual;
import pe.edu.upc.buckner_backend.repositories.IReporteMensualRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IReporteMensualService;

import java.util.List;
import java.util.Optional;

@Service
public class ReporteMensualServiceImplement implements IReporteMensualService {

    private final IReporteMensualRepository rR;

    public ReporteMensualServiceImplement(IReporteMensualRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(ReporteMensual reporteMensual) {
        rR.save(reporteMensual);
    }

    @Override
    public List<ReporteMensual> list() {
        return rR.findAll();
    }

    @Override
    public void update(ReporteMensual reporteMensual) {
        rR.save(reporteMensual);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<ReporteMensual> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<ReporteMensual> listarPorMes(String mes) {
        return rR.findByMesOrderByVersionDesc(mes);
    }
}
