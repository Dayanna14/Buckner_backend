package pe.edu.upc.buckner_backend.repositories;

import java.time.LocalDateTime;
import java.time.LocalDate;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.EntregaLimpieza;

import java.util.List;

@Repository
public interface IEntregaLimpiezaRepository extends JpaRepository<EntregaLimpieza, Long> {
    public List<EntregaLimpieza> findByTurno_IdTurnoOrderByFechaEntregaDesc(Long idTurno);
    public List<EntregaLimpieza> findByEstadoRevisionIgnoreCaseOrderByFechaEntregaAsc(String estadoRevision);
    public List<EntregaLimpieza> findByTurno_User_IdOrderByFechaEntregaDesc(Long idUsuario);

    @Query(value = "SELECT z.nombre, COUNT(e.id_entrega) " +
            "FROM zona z LEFT JOIN turno t ON z.id_zona = t.id_zona " +
            "LEFT JOIN entrega_limpieza e ON t.id_turno = e.id_turno " +
            "GROUP BY z.nombre " +
            "ORDER BY COUNT(e.id_entrega) DESC", nativeQuery = true)
    public List<Object[]> contarEntregasPorZona();

    // RF-145 / HU-100: entregas atrasadas (revisión vencida o corrección vencida)
    @Query(value = "SELECT e.id_entrega, t.id_turno, u.apodo, COALESCE(z.nombre, g.nombre) AS area, e.estado_revision, " +
            "  CASE WHEN e.estado_revision = 'RECHAZADA' THEN e.fecha_limite_correccion ELSE e.fecha_limite_revision END AS limite " +
            "FROM entrega_limpieza e JOIN turno t ON t.id_turno = e.id_turno JOIN users u ON u.id = t.id_usuario " +
            "LEFT JOIN zona z ON z.id_zona = t.id_zona LEFT JOIN grupo_limpieza g ON g.id_grupo = t.id_grupo_limpieza " +
            "WHERE (e.estado_revision IN ('PENDIENTE', 'EN_REVISION') AND e.fecha_limite_revision < CURRENT_TIMESTAMP) " +
            "   OR (e.estado_revision = 'RECHAZADA' AND e.fecha_limite_correccion < CURRENT_TIMESTAMP) " +
            "ORDER BY limite", nativeQuery = true)
    public List<Object[]> listarAtrasadas();

    // RF-146: rechazos por turno (desacuerdos de limpieza), según el historial de estados
    @Query(value = "SELECT e.id_turno, COUNT(h.id_historial) FROM historial_entrega h " +
            "JOIN entrega_limpieza e ON e.id_entrega = h.id_entrega " +
            "WHERE h.estado_nuevo = 'RECHAZADA' GROUP BY e.id_turno ORDER BY COUNT(h.id_historial) DESC", nativeQuery = true)
    public List<Object[]> contarRechazosPorTurno();

    // RF-146: áreas con rechazos recurrentes
    @Query(value = "SELECT COALESCE(z.nombre, g.nombre) AS area, COUNT(h.id_historial) FROM historial_entrega h " +
            "JOIN entrega_limpieza e ON e.id_entrega = h.id_entrega JOIN turno t ON t.id_turno = e.id_turno " +
            "LEFT JOIN zona z ON z.id_zona = t.id_zona LEFT JOIN grupo_limpieza g ON g.id_grupo = t.id_grupo_limpieza " +
            "WHERE h.estado_nuevo = 'RECHAZADA' GROUP BY area ORDER BY COUNT(h.id_historial) DESC", nativeQuery = true)
    public List<Object[]> contarRechazosPorArea();

    // RN-46: entregas rechazadas cuyo plazo de corrección vence en el rango indicado
    public List<EntregaLimpieza> findByEstadoRevisionIgnoreCaseAndFechaLimiteCorreccionBetween(String estado, LocalDateTime desde, LocalDateTime hasta);

    // CA-HU028-07: entregas rechazadas con el plazo de corrección ya vencido
    public List<EntregaLimpieza> findByEstadoRevisionIgnoreCaseAndFechaLimiteCorreccionBefore(String estado, LocalDateTime fecha);
}
