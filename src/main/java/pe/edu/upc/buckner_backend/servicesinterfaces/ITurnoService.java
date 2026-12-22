package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.Turno;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ITurnoService {
    // CRUD
    public void insert(Turno turno);
    public List<Turno> list();
    public void delete(Long id);
    public Optional<Turno> listId(Long id);
    public void update(Turno turno);

    // Métodos personalizados y reporte
    public List<Turno> listarPorUsuario(Long idUsuario);
    public List<Turno> listarPorActividad(String tipoActividad);
    public List<Turno> listarPorEstado(String estado);
    public List<Turno> listarPorRangoFechas(LocalDate inicio, LocalDate fin);
    public List<Object[]> contarTurnosPorUsuaria();

    public List<Object[]> distribucionPorActividad(LocalDate inicio, LocalDate fin);

    public List<Object[]> pendientesPorActividad();

    public boolean existeTurnoMismoDia(Long idUsuario, LocalDate fecha, String tipoActividad, Long idExcluido);

    public List<Turno> listarPendientesEntre(LocalDate desde, LocalDate hasta);
}
