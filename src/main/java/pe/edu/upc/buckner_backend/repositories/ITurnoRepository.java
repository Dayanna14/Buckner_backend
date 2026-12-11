package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Turno;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ITurnoRepository extends JpaRepository<Turno, Integer> {
    // Mis próximos turnos (los que aún no terminan)
    List<Turno> findByUsuarioIdAndFechaFinGreaterThanEqualOrderByFechaInicio(Long idUsuario, LocalDate hoy);

    // Quién tiene cada turno en una fecha (para "Hoy en la casa")
    @Query("SELECT t FROM Turno t WHERE :fecha BETWEEN t.fechaInicio AND t.fechaFin ORDER BY t.tipo")
    List<Turno> turnosDelDia(@Param("fecha") LocalDate fecha);

    // Turnos de un tipo en un rango (ej. ZONA de un mes, para la rotación)
    List<Turno> findByTipoAndFechaInicioBetween(String tipo, LocalDate inicio, LocalDate fin);
}