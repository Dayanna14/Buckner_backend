package pe.edu.upc.buckner_backend.servicesimplements;

import pe.edu.upc.buckner_backend.repositories.IPeriodoEconomicoRepository;
import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.ReporteMensual;
import pe.edu.upc.buckner_backend.repositories.IReporteMensualRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IReporteMensualService;

import java.util.List;
import java.util.Optional;

@Service
public class ReporteMensualServiceImplement implements IReporteMensualService {

    private final IReporteMensualRepository rmR;

    private final IPeriodoEconomicoRepository peR;

    public ReporteMensualServiceImplement(IReporteMensualRepository rmR, IPeriodoEconomicoRepository peR) {
        this.peR = peR;
        this.rmR = rmR;
    }

    @Override
    public void insert(ReporteMensual reporteMensual) {
        rmR.save(reporteMensual);
    }

    @Override
    public List<ReporteMensual> list() {
        return rmR.findAll();
    }

    @Override
    public void update(ReporteMensual reporteMensual) {
        rmR.save(reporteMensual);
    }

    @Override
    public void delete(Long id) {
        rmR.deleteById(id);
    }

    @Override
    public Optional<ReporteMensual> listId(Long id) {
        return rmR.findById(id);
    }

    @Override
    public List<ReporteMensual> listarPorMes(String mes) {
        return rmR.findByMesOrderByVersionDesc(mes);
    }

    @Override
    public boolean mesAprobado(String mes) {
        return rmR.existsByMesAndEstado(mes, "APROBADO") || peR.existsByMesAndEstado(mes, "CERRADO");
    }
}
