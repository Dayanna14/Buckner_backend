package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.PeriodoDelegada;
import pe.edu.upc.buckner_backend.repositories.IPeriodoDelegadaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPeriodoDelegadaService;

import java.util.List;
import java.util.Optional;

@Service
public class PeriodoDelegadaServiceImplement implements IPeriodoDelegadaService {

    private final IPeriodoDelegadaRepository pdR;

    public PeriodoDelegadaServiceImplement(IPeriodoDelegadaRepository pdR) {
        this.pdR = pdR;
    }

    @Override
    public void insert(PeriodoDelegada periodo) {
        pdR.save(periodo);
    }

    @Override
    public List<PeriodoDelegada> list() {
        return pdR.findAll();
    }

    @Override
    public void update(PeriodoDelegada periodo) {
        pdR.save(periodo);
    }

    @Override
    public void delete(Long id) {
        pdR.deleteById(id);
    }

    @Override
    public Optional<PeriodoDelegada> listId(Long id) {
        return pdR.findById(id);
    }

    @Override
    public Optional<PeriodoDelegada> obtenerPorEstado(String estado) {
        return pdR.findByEstadoIgnoreCase(estado);
    }

    @Override
    public List<PeriodoDelegada> listarPorUsuario(Long idUsuario) {
        return pdR.findByUser_IdOrderByFechaInicioDesc(idUsuario);
    }

    @Override
    public boolean existeEstado(String estado) {
        return pdR.existsByEstadoIgnoreCase(estado);
    }

    @Override
    public List<Object[]> contarPeriodosPorUsuaria() {
        return pdR.contarPeriodosPorUsuaria();
    }

    @Override
    public boolean existeCruce(java.time.LocalDate inicio, java.time.LocalDate fin, Long idExcluido) {
        return pdR.existeCruce(inicio, fin, idExcluido == null ? -1L : idExcluido);
    }

    @Override
    public boolean delegadaFueraDePeriodo(Long idUsuario) {
        return pdR.delegadaFueraDePeriodo(idUsuario);
    }
}
