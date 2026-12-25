package pe.edu.upc.buckner_backend.repositories;

import pe.edu.upc.buckner_backend.entities.Gasto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.PeriodoEconomico;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface IPeriodoEconomicoRepository extends JpaRepository<PeriodoEconomico, Long> {
    public Optional<PeriodoEconomico> findByMes(String mes);

    public boolean existsByMesAndEstado(String mes, String estado);

    // Los gastos del mes (sin anulados) en el orden del informe: por grupo y, dentro de cada uno, por fecha
    @Query("SELECT g FROM Gasto g JOIN FETCH g.categoria k LEFT JOIN FETCH g.comprobante c LEFT JOIN FETCH c.proveedor " +
            "WHERE g.fecha BETWEEN :inicio AND :fin AND g.estado <> 'ANULADO' " +
            "ORDER BY k.orden ASC NULLS LAST, k.nombre, g.fecha, g.idGasto")
    public List<Gasto> gastosDelInforme(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    // Gastado por grupo, en el orden del informe. Salen todos los grupos activos (aunque estén en 0)
    // y los inactivos que tengan gastos, para que la suma siempre sea el total del mes
    @Query(value = "SELECT c.id_categoria, c.nombre, c.codigo, COALESCE(SUM(g.monto), 0), COUNT(g.id_gasto) " +
            "FROM categoria_gasto c LEFT JOIN gasto g ON g.id_categoria = c.id_categoria " +
            "AND COALESCE(g.estado, '') <> 'ANULADO' AND g.fecha BETWEEN :inicio AND :fin " +
            "GROUP BY c.id_categoria, c.nombre, c.codigo, c.orden, c.activa " +
            "HAVING c.activa = true OR COUNT(g.id_gasto) > 0 " +
            "ORDER BY c.orden NULLS LAST, c.nombre", nativeQuery = true)
    public List<Object[]> gastadoPorGrupo(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);
}
