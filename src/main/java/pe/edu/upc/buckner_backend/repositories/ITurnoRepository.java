package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Turno;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ITurnoRepository extends JpaRepository<Turno, Long> {
    public List<Turno> findByUser_IdOrderByFechaProgramadaDesc(Long idUsuario);
    public List<Turno> findByTipoActividadIgnoreCaseOrderByFechaProgramadaDesc(String tipoActividad);
    public List<Turno> findByEstadoIgnoreCaseOrderByFechaProgramadaAsc(String estado);
    public List<Turno> findByFechaProgramadaBetweenOrderByFechaProgramadaAsc(LocalDate inicio, LocalDate fin);

    @Query(value = "SELECT u.apodo, COUNT(t.id_turno) " +
            "FROM users u LEFT JOIN turno t ON u.id = t.id_usuario " +
            "WHERE u.enabled = true " +
            "GROUP BY u.apodo " +
            "ORDER BY COUNT(t.id_turno) ASC, u.apodo ASC", nativeQuery = true)
    public List<Object[]> contarTurnosPorUsuaria();

    // RF-147 / HU-101: responsabilidades por beneficiaria y actividad
    @Query(value = "SELECT u.apodo, t.tipo_actividad, COUNT(t.id_turno) FROM turno t JOIN users u ON u.id = t.id_usuario " +
            "WHERE t.fecha_programada BETWEEN :inicio AND :fin " +
            "GROUP BY u.apodo, t.tipo_actividad ORDER BY u.apodo, t.tipo_actividad", nativeQuery = true)
    public List<Object[]> distribucionPorActividad(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    // RF-154: actividades pendientes por tipo y cuántas ya están vencidas
    @Query(value = "SELECT t.tipo_actividad, COUNT(t.id_turno), " +
            "  SUM(CASE WHEN t.fecha_programada < CURRENT_DATE THEN 1 ELSE 0 END) " +
            "FROM turno t WHERE t.estado IN ('PENDIENTE', 'EN_CURSO') " +
            "GROUP BY t.tipo_actividad ORDER BY t.tipo_actividad", nativeQuery = true)
    public List<Object[]> pendientesPorActividad();

    // La usuaria no puede tener dos turnos de la misma actividad el mismo día
    public boolean existsByUser_IdAndFechaProgramadaAndTipoActividadIgnoreCaseAndIdTurnoNot(Long idUsuario, LocalDate fecha, String tipoActividad, Long idTurno);

    // RF-108 / HU-072: turnos pendientes que vencen entre dos fechas (para los recordatorios)
    public List<Turno> findByEstadoIgnoreCaseAndFechaProgramadaBetween(String estado, LocalDate desde, LocalDate hasta);
}
