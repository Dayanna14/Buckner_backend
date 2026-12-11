package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.Turno;

import java.time.LocalDate;
import java.util.List;

public interface ITurnoService {
    // CRUD
    List<Turno> list();
    Turno listId(int id);
    Turno insert(Turno turno);
    Turno update(Turno turno);
    void delete(int id);

    // Consultas propias
    List<Turno> misTurnos(Long idUsuario, LocalDate hoy);
    List<Turno> turnosDelDia(LocalDate fecha);
    List<Turno> listarPorTipoYRango(String tipo, LocalDate inicio, LocalDate fin);
}
