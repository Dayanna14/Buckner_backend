package pe.edu.upc.buckner_backend.repositories;

import java.time.LocalDate;

import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.PeriodoDelegada;

import java.util.List;
import java.util.Optional;

@Repository
public interface IPeriodoDelegadaRepository extends JpaRepository<PeriodoDelegada, Long> {

    public Optional<PeriodoDelegada> findByEstadoIgnoreCase(String estado);

    public List<PeriodoDelegada> findByUser_IdOrderByFechaInicioDesc(Long idUsuario);

    public boolean existsByEstadoIgnoreCase(String estado);

    // Consulta nativa para contar cuántos períodos de delegación ha ejercido cada usuaria
    @Query(value = "SELECT u.apodo, COUNT(p.id_periodo) " +
            "FROM users u LEFT JOIN periodo_delegada p " +
            "ON u.id = p.id_usuario " +
            "WHERE u.enabled = true " +
            "GROUP BY u.apodo " +
            "ORDER BY COUNT(p.id_periodo) ASC, u.apodo ASC", nativeQuery = true)
    public List<Object[]> contarPeriodosPorUsuaria();

    // Períodos PROGRAMADA o ACTIVA cuyas fechas se cruzan con [inicio, fin], sin contar el período idExcluido
    @Query(value = "SELECT COUNT(p.id_periodo) > 0 FROM periodo_delegada p " +
            "WHERE p.estado IN ('PROGRAMADA', 'ACTIVA') " +
            "AND p.fecha_inicio <= :fin AND p.fecha_fin >= :inicio " +
            "AND p.id_periodo <> :idExcluido", nativeQuery = true)
    public boolean existeCruce(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin, @Param("idExcluido") Long idExcluido);

    // Una DELEGADA (que no es ADMIN) solo aprueba dentro de un período ACTIVA que incluya hoy
    @Query(value = "SELECT COUNT(r.id) > 0 FROM roles r " +
            "WHERE r.user_id = :idUsuario AND r.rol = 'DELEGADA' " +
            "AND NOT EXISTS (SELECT 1 FROM roles a WHERE a.user_id = r.user_id AND a.rol = 'ADMIN') " +
            "AND NOT EXISTS (SELECT 1 FROM periodo_delegada p WHERE p.id_usuario = r.user_id AND p.estado = 'ACTIVA' " +
            "  AND CURRENT_DATE BETWEEN p.fecha_inicio AND p.fecha_fin)", nativeQuery = true)
    public boolean delegadaFueraDePeriodo(@Param("idUsuario") Long idUsuario);
}
