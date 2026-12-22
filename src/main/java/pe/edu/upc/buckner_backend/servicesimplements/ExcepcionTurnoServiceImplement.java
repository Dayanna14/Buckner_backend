package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.ExcepcionTurno;
import pe.edu.upc.buckner_backend.repositories.IExcepcionTurnoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IExcepcionTurnoService;

import java.util.List;
import java.util.Optional;

@Service
public class ExcepcionTurnoServiceImplement implements IExcepcionTurnoService {

    private final IExcepcionTurnoRepository etR;

    public ExcepcionTurnoServiceImplement(IExcepcionTurnoRepository etR) {
        this.etR = etR;
    }

    @Override
    public void insert(ExcepcionTurno excepcionTurno) {
        etR.save(excepcionTurno);
    }

    @Override
    public List<ExcepcionTurno> list() {
        return etR.findAll();
    }

    @Override
    public void update(ExcepcionTurno excepcionTurno) {
        etR.save(excepcionTurno);
    }

    @Override
    public void delete(Long id) {
        etR.deleteById(id);
    }

    @Override
    public Optional<ExcepcionTurno> listId(Long id) {
        return etR.findById(id);
    }

    @Override
    public List<ExcepcionTurno> listarPorTurno(Long idTurno) {
        return etR.findByTurno_IdTurno(idTurno);
    }

    @Override
    public List<ExcepcionTurno> listarPorEstado(String estado) {
        return etR.findByEstadoIgnoreCase(estado);
    }

    @Override
    public boolean tieneExcepcionAprobada(Long idTurno) {
        return etR.existsByTurno_IdTurnoAndEstado(idTurno, "APROBADA");
    }

    @Override
    public List<ExcepcionTurno> listarSustitucionesAprobadas(Long idTurno) {
        return etR.findByTurno_IdTurnoAndEstadoAndSustitutaIsNotNull(idTurno, "APROBADA");
    }
}
