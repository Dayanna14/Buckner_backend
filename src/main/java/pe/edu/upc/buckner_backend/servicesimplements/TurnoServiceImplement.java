package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Turno;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.ITurnoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.ITurnoService;

import java.time.LocalDate;
import java.util.List;

@Service
public class TurnoServiceImplement implements ITurnoService {
    private final ITurnoRepository repo;

    public TurnoServiceImplement(ITurnoRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Turno> list() {
        return repo.findAll();
    }

    @Override
    public Turno listId(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Turno no encontrado: " + id));
    }

    @Override
    public Turno insert(Turno turno) {
        return repo.save(turno);
    }

    @Override
    public Turno update(Turno turno) {
        listId(turno.getIdTurno());
        return repo.save(turno);
    }

    @Override
    public void delete(int id) {
        listId(id);
        repo.deleteById(id);
    }

    @Override
    public List<Turno> misTurnos(Long idUsuario, LocalDate hoy) {
        return repo.findByUsuarioIdAndFechaFinGreaterThanEqualOrderByFechaInicio(idUsuario, hoy);
    }

    @Override
    public List<Turno> turnosDelDia(LocalDate fecha) {
        return repo.turnosDelDia(fecha);
    }

    @Override
    public List<Turno> listarPorTipoYRango(String tipo, LocalDate inicio, LocalDate fin) {
        return repo.findByTipoAndFechaInicioBetween(tipo, inicio, fin);
    }
}