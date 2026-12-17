package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.PeriodoDelegada;
import pe.edu.upc.buckner_backend.repositories.IPeriodoDelegadaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPeriodoDelegadaService;

import java.util.List;
import java.util.Optional;

@Service
public class PeriodoDelegadaServiceImplement implements IPeriodoDelegadaService {

    private final IPeriodoDelegadaRepository pR;

    public PeriodoDelegadaServiceImplement(IPeriodoDelegadaRepository pR) {
        this.pR = pR;
    }

    @Override
    public void insert(PeriodoDelegada periodo) {
        pR.save(periodo);
    }

    @Override
    public List<PeriodoDelegada> list() {
        return pR.findAll();
    }

    @Override
    public void update(PeriodoDelegada periodo) {
        pR.save(periodo);
    }

    @Override
    public void delete(Long id) {
        pR.deleteById(id);
    }

    @Override
    public Optional<PeriodoDelegada> listId(Long id) {
        return pR.findById(id);
    }

    @Override
    public Optional<PeriodoDelegada> obtenerPorEstado(String estado) {
        return pR.findByEstadoIgnoreCase(estado);
    }

    @Override
    public List<PeriodoDelegada> listarPorUsuario(Long idUsuario) {
        return pR.findByUser_IdOrderByFechaInicioDesc(idUsuario);
    }

    @Override
    public boolean existeEstado(String estado) {
        return pR.existsByEstadoIgnoreCase(estado);
    }

    @Override
    public List<Object[]> contarPeriodosPorUsuaria() {
        return pR.contarPeriodosPorUsuaria();
    }

    @Override
    public boolean existeCruce(java.time.LocalDate inicio, java.time.LocalDate fin, Long idExcluido) {
        return pR.existeCruce(inicio, fin, idExcluido == null ? -1L : idExcluido);
    }
}
