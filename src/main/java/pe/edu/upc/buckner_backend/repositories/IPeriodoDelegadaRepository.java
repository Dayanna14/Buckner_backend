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
    @Query("SELECT COUNT(p) > 0 FROM PeriodoDelegada p " +
            "WHERE p.estado IN ('PROGRAMADA', 'ACTIVA') " +
            "AND p.fechaInicio <= :fin AND p.fechaFin >= :inicio " +
            "AND p.idPeriodo <> :idExcluido")
    public boolean existeCruce(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin, @Param("idExcluido") Long idExcluido);
}
