package pe.edu.upc.buckner_backend.repositories;

import java.time.LocalDate;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.ListaCompra;

import java.util.List;

@Repository
public interface IListaCompraRepository  extends JpaRepository<ListaCompra, Long> {
    public List<ListaCompra> findByCerrada(Boolean cerrada);

    // RN-64 a RN-67 / HU-050 y HU-051: lo que pide el menú (cantidad por persona x personas, sumando todos
    // sus platos) menos lo que hay hoy en la despensa (sube con las compras, baja al cocinar
    // y se corrige con cada conteo). «verificado» es falso si nadie lo contó ni lo movió en los últimos 35 días.
    // De lo que hay se aparta lo que piden los platos que faltan cocinar antes de que empiece esa semana.
    @Query(value = "WITH pedido AS (" +
            "  SELECT ip.id_producto, SUM(ip.cantidad_por_persona) * :personas AS cantidad FROM plato_menu pm " +
            "  JOIN ingrediente_plato ip ON ip.id_version = pm.id_version WHERE pm.id_menu = :idMenu GROUP BY ip.id_producto), " +
            "antes AS (" +
            "  SELECT ip.id_producto, SUM(ip.cantidad_por_persona) * :personas AS cantidad FROM plato_menu pm " +
            "  JOIN menu_semanal ms ON ms.id_menu_semanal = pm.id_menu AND ms.estado IN ('APROBADO', 'PUBLICADO') " +
            "  JOIN ingrediente_plato ip ON ip.id_version = pm.id_version " +
            "  WHERE pm.id_menu <> :idMenu AND pm.fecha >= CAST(now() AT TIME ZONE 'America/Lima' AS date) " +
            "  AND pm.fecha < (SELECT x.fecha_inicio FROM menu_semanal x WHERE x.id_menu_semanal = :idMenu) " +
            "  AND NOT EXISTS (SELECT 1 FROM movimiento_inventario m WHERE m.observacion LIKE 'Cocina del ' || pm.fecha || '%') " +
            "  GROUP BY ip.id_producto), " +
            "queda AS (" +
            "  SELECT p.id_producto, GREATEST(0, COALESCE(p.stock_estimado, 0) - COALESCE(a.cantidad, 0)) AS cantidad " +
            "  FROM producto p LEFT JOIN antes a ON a.id_producto = p.id_producto) " +
            "SELECT p.id_producto, p.nombre, p.unidad, e.cantidad AS necesaria, q.cantidad AS hay, " +
            "  GREATEST(0, e.cantidad - q.cantidad) AS por_comprar, " +
            "  (EXISTS (SELECT 1 FROM movimiento_inventario m WHERE m.id_producto = p.id_producto AND m.fecha >= CURRENT_DATE - 35) " +
            "   OR EXISTS (SELECT 1 FROM inventario_detalle d JOIN inventario_mensual im ON im.id_inventario = d.id_inventario " +
            "              WHERE d.id_producto = p.id_producto AND im.fecha_conteo >= CURRENT_DATE - 35)) AS verificado, p.compra, p.categoria " +
            "FROM pedido e JOIN producto p ON p.id_producto = e.id_producto JOIN queda q ON q.id_producto = p.id_producto " +
            "ORDER BY p.nombre", nativeQuery = true)
    public List<Object[]> calcularCompra(@Param("idMenu") Long idMenu, @Param("personas") int personas);

    // HU-053: listas por rango de fechas, responsable y estado; todos los filtros son opcionales
    @Query(value = "SELECT l.* FROM lista_compra l " +
            "WHERE (CAST(:inicio AS date) IS NULL OR l.fecha >= CAST(:inicio AS date)) " +
            "AND (CAST(:fin AS date) IS NULL OR l.fecha <= CAST(:fin AS date)) " +
            "AND (CAST(:idUsuario AS bigint) IS NULL OR l.id_usuario = CAST(:idUsuario AS bigint)) " +
            "AND (CAST(:cerrada AS boolean) IS NULL OR l.cerrada = CAST(:cerrada AS boolean)) " +
            "ORDER BY l.fecha DESC", nativeQuery = true)
    public List<ListaCompra> buscar(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin,
                                    @Param("idUsuario") Long idUsuario, @Param("cerrada") Boolean cerrada);
}
