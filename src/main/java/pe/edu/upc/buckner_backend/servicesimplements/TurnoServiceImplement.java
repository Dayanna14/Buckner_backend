package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Turno;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.ITurnoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.ITurnoService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TurnoServiceImplement implements ITurnoService {
    private final ITurnoRepository tR;

    public TurnoServiceImplement(ITurnoRepository tR) {
        this.tR = tR;
    }

    @Override
    public void insert(Turno turno) {
        tR.save(turno);
    }

    @Override
    public List<Turno> list() {
        return tR.findAll();
    }

    @Override
    public void delete(Long id) {
        tR.deleteById(id);
    }

    @Override
    public Optional<Turno> listId(Long id) {
        return tR.findById(id);
    }

    @Override
    public void update(Turno turno) {
        tR.save(turno);
    }

    @Override
    public List<Turno> listarPorUsuario(Long idUsuario) {
        return tR.findByUser_IdOrderByFechaProgramadaDesc(idUsuario);
    }

    @Override
    public List<Turno> listarPorActividad(String tipoActividad) {
        return tR.findByTipoActividadIgnoreCaseOrderByFechaProgramadaDesc(tipoActividad);
    }

    @Override
    public List<Turno> listarPorEstado(String estado) {
        return tR.findByEstadoIgnoreCaseOrderByFechaProgramadaAsc(estado);
    }

    @Override
    public List<Turno> listarPorRangoFechas(LocalDate inicio, LocalDate fin) {
        return tR.findByFechaProgramadaBetweenOrderByFechaProgramadaAsc(inicio, fin);
    }

    @Override
    public List<Object[]> contarTurnosPorUsuaria() {
        return tR.contarTurnosPorUsuaria();
    }

    @Override
    public List<Object[]> distribucionPorActividad(LocalDate inicio, LocalDate fin) {
        return tR.distribucionPorActividad(inicio, fin);
    }

    @Override
    public List<Object[]> pendientesPorActividad() {
        return tR.pendientesPorActividad();
    }

    @Override
    public boolean existeTurnoMismoDia(Long idUsuario, LocalDate fecha, String tipoActividad, Long idExcluido) {
        return tR.existsByUser_IdAndFechaProgramadaAndTipoActividadIgnoreCaseAndIdTurnoNot(idUsuario, fecha, tipoActividad, idExcluido == null ? -1L : idExcluido);
    }

    @Override
    public List<Turno> listarPendientesEntre(LocalDate desde, LocalDate hasta) {
        return tR.findByEstadoIgnoreCaseAndFechaProgramadaBetween("PENDIENTE", desde, hasta);
    }
}
