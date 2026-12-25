package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.PeriodoEconomico;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IPeriodoEconomicoService {
    public void insert(PeriodoEconomico periodo);
    public void update(PeriodoEconomico periodo);

    // Métodos personalizados de RedBeca
    public Optional<PeriodoEconomico> buscarPorMes(String mes);
    public List<Object[]> gastadoPorGrupo(LocalDate inicio, LocalDate fin);
}
