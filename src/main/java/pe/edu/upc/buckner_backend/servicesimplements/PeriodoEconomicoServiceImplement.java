package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.PeriodoEconomico;
import pe.edu.upc.buckner_backend.repositories.IPeriodoEconomicoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPeriodoEconomicoService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class PeriodoEconomicoServiceImplement implements IPeriodoEconomicoService {
    private final IPeriodoEconomicoRepository peR;

    public PeriodoEconomicoServiceImplement(IPeriodoEconomicoRepository peR) {
        this.peR = peR;
    }

    @Override
    public void insert(PeriodoEconomico periodo) {
        peR.save(periodo);
    }

    @Override
    public void update(PeriodoEconomico periodo) {
        peR.save(periodo);
    }

    @Override
    public Optional<PeriodoEconomico> buscarPorMes(String mes) {
        return peR.findByMes(mes);
    }

    @Override
    public List<Object[]> gastadoPorGrupo(LocalDate inicio, LocalDate fin) {
        return peR.gastadoPorGrupo(inicio, fin);
    }
}
