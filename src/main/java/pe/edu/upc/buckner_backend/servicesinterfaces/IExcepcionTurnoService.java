package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.ExcepcionTurno;

import java.util.List;
import java.util.Optional;

public interface IExcepcionTurnoService {
    public void insert(ExcepcionTurno excepcionTurno);
    public List<ExcepcionTurno> list();
    public void update(ExcepcionTurno excepcionTurno);
    public void delete(Long id);
    public Optional<ExcepcionTurno> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<ExcepcionTurno> listarPorTurno(Long idTurno);
    public List<ExcepcionTurno> listarPorEstado(String estado);

    public boolean tieneExcepcionAprobada(Long idTurno);

    public List<ExcepcionTurno> listarSustitucionesAprobadas(Long idTurno);
}
