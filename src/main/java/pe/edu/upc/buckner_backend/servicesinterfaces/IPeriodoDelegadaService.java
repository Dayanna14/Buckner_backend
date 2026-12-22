package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.PeriodoDelegada;

import java.util.List;
import java.util.Optional;

public interface IPeriodoDelegadaService {
    public void insert(PeriodoDelegada periodo);
    public List<PeriodoDelegada> list();
    public void update(PeriodoDelegada periodo);
    public void delete(Long id);
    public Optional<PeriodoDelegada> listId(Long id);

    // Métodos personalizados de RedBeca
    public Optional<PeriodoDelegada> obtenerPorEstado(String estado);
    public List<PeriodoDelegada> listarPorUsuario(Long idUsuario);
    public boolean existeEstado(String estado);
    public List<Object[]> contarPeriodosPorUsuaria();
    public boolean existeCruce(java.time.LocalDate inicio, java.time.LocalDate fin, Long idExcluido);

    public boolean delegadaFueraDePeriodo(Long idUsuario);
}
