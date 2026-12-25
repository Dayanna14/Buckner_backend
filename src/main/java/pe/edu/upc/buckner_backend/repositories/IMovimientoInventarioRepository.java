package pe.edu.upc.buckner_backend.repositories;

import java.time.LocalDate;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.MovimientoInventario;

import java.util.List;

@Repository
public interface IMovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {
    public List<MovimientoInventario> findByProducto_IdProductoOrderByFechaDesc(Long idProducto);

    // RF-149: productos de mayor consumo (salidas) en un período
    @Query(value = "SELECT p.nombre, p.unidad, SUM(m.cantidad) FROM movimiento_inventario m " +
            "JOIN producto p ON p.id_producto = m.id_producto " +
            "WHERE m.tipo = 'SALIDA' AND CAST(m.fecha AS date) BETWEEN :inicio AND :fin " +
            "GROUP BY p.nombre, p.unidad ORDER BY SUM(m.cantidad) DESC", nativeQuery = true)
    public List<Object[]> mayorConsumo(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    public boolean existsByObservacionStartingWith(String nota);

    // Lo que se gastó de cada producto desde una fecha (sin las compras anuladas)
    @Query(value = "SELECT m.id_producto, SUM(m.cantidad) FROM movimiento_inventario m " +
            "WHERE m.tipo = 'SALIDA' AND m.fecha >= :desde AND COALESCE(m.observacion, '') NOT LIKE 'Se anuló%' " +
            "GROUP BY m.id_producto", nativeQuery = true)
    public List<Object[]> gastadoDesde(@Param("desde") LocalDate desde);
}
