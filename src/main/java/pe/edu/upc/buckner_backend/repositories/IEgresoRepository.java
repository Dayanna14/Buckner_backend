package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Egreso;

import java.util.List;

@Repository
public interface IEgresoRepository extends JpaRepository<Egreso, Long> {
    public List<Egreso> findByEstadoIgnoreCase(String estado);

    // HU-095: egresos CONFIRMADOS cuya fecha ya llegó (se ejecutan en la tarea diaria)
    public List<Egreso> findByEstadoIgnoreCaseAndFechaProgramadaLessThanEqual(String estado, LocalDate fecha);

    // HU-098: responsabilidades de la beneficiaria que egresa (turnos desde una fecha, entregas sin aceptar,
    // listas sin rendición aprobada, comprobantes sin confirmar y períodos de delegada vigentes)
    @Query(value = "SELECT 'TURNO' AS tipo, t.id_turno AS id, t.tipo_actividad || ' del ' || t.fecha_programada AS detalle, t.fecha_programada AS fecha, " +
            "  CASE WHEN EXISTS (SELECT 1 FROM excepcion_turno x WHERE x.id_turno = t.id_turno AND x.estado = 'APROBADA' AND x.id_sustituta IS NOT NULL) " +
            "       THEN 'REASIGNADO' ELSE t.estado END AS estado " +
            "FROM turno t WHERE t.id_usuario = :idUsuario AND t.fecha_programada >= :desde " +
            "UNION ALL " +
            "SELECT 'ENTREGA_LIMPIEZA', e.id_entrega, 'Entrega de limpieza (intento ' || COALESCE(e.intento, 1) || ')', CAST(e.fecha_entrega AS date), e.estado_revision " +
            "FROM entrega_limpieza e JOIN turno t ON t.id_turno = e.id_turno " +
            "WHERE t.id_usuario = :idUsuario AND e.estado_revision NOT LIKE 'ACEPTADA%' " +
            "UNION ALL " +
            "SELECT 'LISTA_COMPRA', l.id_lista, 'Lista de compra ' || l.tipo, l.fecha, " +
            "  CASE WHEN l.cerrada THEN 'SIN_RENDICION_APROBADA' ELSE 'ABIERTA' END " +
            "FROM lista_compra l WHERE l.id_usuario = :idUsuario " +
            "AND NOT EXISTS (SELECT 1 FROM rendicion_compra r WHERE r.id_lista = l.id_lista AND r.estado = 'APROBADA') " +
            "UNION ALL " +
            "SELECT 'COMPROBANTE', c.id_comprobante, 'Comprobante ' || c.serie || '-' || c.numero, c.fecha, 'SIN_CONFIRMAR' " +
            "FROM comprobante c WHERE c.id_usuario = :idUsuario AND c.id_confirmado_por IS NULL " +
            "UNION ALL " +
            "SELECT 'DELEGADA', p.id_periodo, 'Período de delegada hasta el ' || p.fecha_fin, p.fecha_inicio, p.estado " +
            "FROM periodo_delegada p WHERE p.id_usuario = :idUsuario AND p.estado IN ('PROGRAMADA', 'ACTIVA') " +
            "ORDER BY 4", nativeQuery = true)
    public List<Object[]> pendientesDeUsuaria(@Param("idUsuario") Long idUsuario, @Param("desde") LocalDate desde);
}
