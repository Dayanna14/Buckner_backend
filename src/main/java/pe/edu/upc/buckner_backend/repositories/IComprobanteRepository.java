package pe.edu.upc.buckner_backend.repositories;

import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Comprobante;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface IComprobanteRepository extends JpaRepository<Comprobante, Long> {
    public List<Comprobante> findByListaCompra_IdLista(Long idLista);

    // Gasto de compras por mes y tipo de lista (pantalla de inicio del frontend)
    @Query(value = "SELECT TO_CHAR(c.fecha, 'YYYY-MM') AS mes, l.tipo, SUM(c.total), COUNT(c.id_comprobante) " +
            "FROM comprobante c JOIN lista_compra l ON l.id_lista = c.id_lista " +
            "WHERE c.fecha BETWEEN :inicio AND :fin AND c.anulado IS NOT TRUE GROUP BY mes, l.tipo ORDER BY mes, l.tipo", nativeQuery = true)
    public List<Object[]> gastoPorMesYTipo(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    // No se registra dos veces el mismo comprobante: misma tienda, tipo, serie y número (00001234 es igual a 1234).
    // Si alguno de los dos no tiene tienda o tipo (los registrados antes), ese dato no los diferencia
    @Query(value = "SELECT COUNT(c.id_comprobante) > 0 FROM comprobante c " +
            "WHERE c.anulado IS NOT TRUE AND UPPER(TRIM(c.serie)) = UPPER(TRIM(:serie)) " +
            "AND LTRIM(UPPER(TRIM(c.numero)), '0') = LTRIM(UPPER(TRIM(:numero)), '0') " +
            "AND c.id_comprobante <> :idExcluido " +
            "AND (c.id_proveedor IS NULL OR CAST(:idProveedor AS bigint) IS NULL OR c.id_proveedor = CAST(:idProveedor AS bigint)) " +
            "AND (c.tipo IS NULL OR CAST(:tipo AS varchar) IS NULL OR c.tipo = CAST(:tipo AS varchar))", nativeQuery = true)
    public boolean existeDocumento(@Param("idProveedor") Long idProveedor, @Param("tipo") String tipo, @Param("serie") String serie,
                                   @Param("numero") String numero, @Param("idExcluido") Long idExcluido);

    // El mismo documento ya registrado, para decir quién lo subió y cuándo
    @Query(value = "SELECT c.* FROM comprobante c LEFT JOIN proveedor p ON p.id_proveedor = c.id_proveedor " +
            "WHERE c.anulado IS NOT TRUE AND UPPER(TRIM(c.serie)) = UPPER(TRIM(:serie)) " +
            "AND LTRIM(UPPER(TRIM(c.numero)), '0') = LTRIM(UPPER(TRIM(:numero)), '0') " +
            "AND (p.ruc IS NULL OR CAST(:ruc AS varchar) IS NULL OR p.ruc = CAST(:ruc AS varchar)) " +
            "AND (c.tipo IS NULL OR CAST(:tipo AS varchar) IS NULL OR c.tipo = CAST(:tipo AS varchar)) " +
            "ORDER BY c.id_comprobante LIMIT 1", nativeQuery = true)
    public Optional<Comprobante> buscarDocumento(@Param("ruc") String ruc, @Param("tipo") String tipo,
                                                 @Param("serie") String serie, @Param("numero") String numero);

    public List<Comprobante> findTop20ByUsuario_IdOrderByFechaDescIdComprobanteDesc(Long idUsuario);

    // Último número del talonario de recibos de Buckner
    @Query(value = "SELECT MAX(n) FROM (SELECT CAST(c.numero AS bigint) AS n FROM comprobante c " +
            "WHERE c.tipo = 'R' AND c.numero ~ '^[0-9]{1,9}$' UNION ALL SELECT r.numero FROM recibo_anulado r) t", nativeQuery = true)
    public Long ultimoRecibo();

    // Suma de los comprobantes de una lista (para cuadrar la rendición)
    @Query(value = "SELECT COALESCE(SUM(c.total), 0) FROM comprobante c WHERE c.id_lista = :idLista AND c.anulado IS NOT TRUE", nativeQuery = true)
    public BigDecimal sumarPorLista(@Param("idLista") Long idLista);

    public boolean existsByListaCompra_IdListaAndConfirmadoPorIsNull(Long idLista);

    // Recibos de Buckner ya registrados (también los de gastos anulados: el papel existe), del número menor al mayor
    @Query(value = "SELECT CAST(c.numero AS bigint) AS n, MAX(c.fecha) AS f FROM comprobante c " +
            "WHERE c.tipo = 'R' AND c.numero ~ '^[0-9]{1,9}$' GROUP BY n ORDER BY n", nativeQuery = true)
    public List<Object[]> recibosRegistrados();
}
