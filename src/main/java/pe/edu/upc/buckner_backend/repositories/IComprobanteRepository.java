package pe.edu.upc.buckner_backend.repositories;

import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Comprobante;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IComprobanteRepository extends JpaRepository<Comprobante, Long> {
    public List<Comprobante> findByListaCompra_IdLista(Long idLista);

    // Gasto de compras por mes y tipo de lista (pantalla de inicio del frontend)
    @Query(value = "SELECT TO_CHAR(c.fecha, 'YYYY-MM') AS mes, l.tipo, SUM(c.total), COUNT(c.id_comprobante) " +
            "FROM comprobante c JOIN lista_compra l ON l.id_lista = c.id_lista " +
            "WHERE c.fecha BETWEEN :inicio AND :fin GROUP BY mes, l.tipo ORDER BY mes, l.tipo", nativeQuery = true)
    public List<Object[]> gastoPorMesYTipo(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    // No se registran dos comprobantes con la misma serie y número
    public boolean existsBySerieIgnoreCaseAndNumeroIgnoreCaseAndIdComprobanteNot(String serie, String numero, Long idComprobante);

    // Suma de los comprobantes de una lista (para cuadrar la rendición)
    @Query(value = "SELECT COALESCE(SUM(c.total), 0) FROM comprobante c WHERE c.id_lista = :idLista", nativeQuery = true)
    public BigDecimal sumarPorLista(@Param("idLista") Long idLista);

    public boolean existsByListaCompra_IdListaAndConfirmadoPorIsNull(Long idLista);
}
