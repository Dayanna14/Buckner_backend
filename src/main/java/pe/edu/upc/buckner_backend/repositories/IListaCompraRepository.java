package pe.edu.upc.buckner_backend.repositories;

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
    // sus platos) menos lo contado en el último inventario mensual CERRADO. Lo estimado no se descuenta.
    @Query(value = "SELECT p.id_producto, p.nombre, p.unidad, " +
            "  SUM(ip.cantidad_por_persona) * :personas AS necesaria, " +
            "  d.cantidad_contada, " +
            "  GREATEST(0, SUM(ip.cantidad_por_persona) * :personas - COALESCE(d.cantidad_contada, 0)) AS por_comprar, " +
            "  d.cantidad_contada IS NOT NULL AS verificado " +
            "FROM plato_menu pm " +
            "JOIN ingrediente_plato ip ON ip.id_version = pm.id_version " +
            "JOIN producto p ON p.id_producto = ip.id_producto " +
            "LEFT JOIN inventario_detalle d ON d.id_producto = p.id_producto AND d.id_inventario = " +
            "  (SELECT im.id_inventario FROM inventario_mensual im WHERE im.estado = 'CERRADO' AND im.fecha_conteo IS NOT NULL " +
            "   ORDER BY im.fecha_conteo DESC LIMIT 1) " +
            "WHERE pm.id_menu = :idMenu " +
            "GROUP BY p.id_producto, p.nombre, p.unidad, d.cantidad_contada " +
            "ORDER BY p.nombre", nativeQuery = true)
    public List<Object[]> calcularCompra(@Param("idMenu") Long idMenu, @Param("personas") int personas);
}
