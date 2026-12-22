package pe.edu.upc.buckner_backend.repositories;

import java.math.BigDecimal;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Gasto;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IGastoRepository extends JpaRepository<Gasto, Long> {
    public List<Gasto> findByCategoria_IdCategoria(Long idCategoria);
    public List<Gasto> findByFechaBetweenOrderByFechaAsc(LocalDate inicio, LocalDate fin);

    // RF-150 / HU-103: gastos por categoría en un período (sin anulados)
    @Query(value = "SELECT c.nombre, SUM(g.monto), COUNT(g.id_gasto) FROM gasto g " +
            "JOIN categoria_gasto c ON c.id_categoria = g.id_categoria " +
            "WHERE g.estado <> 'ANULADO' AND g.fecha BETWEEN :inicio AND :fin " +
            "GROUP BY c.nombre ORDER BY SUM(g.monto) DESC", nativeQuery = true)
    public List<Object[]> gastosPorCategoria(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    // RF-151 / HU-090 / HU-104: total de gastos por mes, para comparar períodos
    @Query(value = "SELECT TO_CHAR(g.fecha, 'YYYY-MM') AS mes, SUM(g.monto), COUNT(g.id_gasto) FROM gasto g " +
            "WHERE g.estado <> 'ANULADO' AND g.fecha BETWEEN :inicio AND :fin " +
            "GROUP BY mes ORDER BY mes", nativeQuery = true)
    public List<Object[]> gastosPorMes(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    // Gastos del rango (no anulados) cuyo comprobante todavía no fue confirmado
    @Query(value = "SELECT COUNT(g.id_gasto) > 0 FROM gasto g " +
            "JOIN comprobante c ON c.id_comprobante = g.id_comprobante " +
            "WHERE g.fecha BETWEEN :inicio AND :fin AND COALESCE(g.estado, '') <> 'ANULADO' " +
            "AND c.id_confirmado_por IS NULL", nativeQuery = true)
    public boolean existenSinConfirmar(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    // Gastos del rango (no anulados) sin comprobante ni justificación autorizada
    @Query(value = "SELECT COUNT(g.id_gasto) > 0 FROM gasto g " +
            "WHERE g.fecha BETWEEN :inicio AND :fin AND COALESCE(g.estado, '') <> 'ANULADO' " +
            "AND g.id_comprobante IS NULL AND g.id_justificacion_autorizada_por IS NULL", nativeQuery = true)
    public boolean existenSinSustento(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    // Total de gastos del rango que no están anulados (total del reporte mensual)
    @Query(value = "SELECT COALESCE(SUM(g.monto), 0) FROM gasto g " +
            "WHERE g.fecha BETWEEN :inicio AND :fin AND COALESCE(g.estado, '') <> 'ANULADO'", nativeQuery = true)
    public BigDecimal sumarPorRango(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);
}
