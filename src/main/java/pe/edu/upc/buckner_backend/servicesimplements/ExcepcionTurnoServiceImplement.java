package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.ExcepcionTurno;
import pe.edu.upc.buckner_backend.repositories.IExcepcionTurnoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IExcepcionTurnoService;

import java.util.List;
import java.util.Optional;

@Service
public class ExcepcionTurnoServiceImplement implements IExcepcionTurnoService {

    private final IExcepcionTurnoRepository rR;

    public ExcepcionTurnoServiceImplement(IExcepcionTurnoRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(ExcepcionTurno excepcionTurno) {
        rR.save(excepcionTurno);
    }

    @Override
    public List<ExcepcionTurno> list() {
        return rR.findAll();
    }

    @Override
    public void update(ExcepcionTurno excepcionTurno) {
        rR.save(excepcionTurno);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<ExcepcionTurno> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<ExcepcionTurno> listarPorTurno(Long idTurno) {
        return rR.findByTurno_IdTurno(idTurno);
    }

    @Override
    public List<ExcepcionTurno> listarPorEstado(String estado) {
        return rR.findByEstadoIgnoreCase(estado);
    }
}
