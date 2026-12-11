package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Comprobante;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IComprobanteRepository extends JpaRepository<Comprobante, Integer> {
    // Evita subir la misma factura dos veces
    boolean existsBySerieAndNumero(String serie, String numero);

    // Vueltos por recibir (solo admin)
    List<Comprobante> findByVueltoRecibidoFalse();

    // Reporte: gasto por mes y tipo de compra (solo admin)
    @Query(value = "SELECT to_char(c.fecha, 'YYYY-MM') AS mes, l.tipo, SUM(c.total) AS gasto, COUNT(*) AS facturas " +
            "FROM comprobante c JOIN lista_compra l ON l.id_lista = c.id_lista " +
            "WHERE c.fecha BETWEEN :inicio AND :fin GROUP BY 1, 2 ORDER BY 1, 2", nativeQuery = true)
    List< Object[]> gastoPorMes(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);
}