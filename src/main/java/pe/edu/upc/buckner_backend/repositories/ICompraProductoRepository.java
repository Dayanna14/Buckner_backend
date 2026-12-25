package pe.edu.upc.buckner_backend.repositories;

import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.CompraProducto;

import java.util.List;

@Repository
public interface ICompraProductoRepository extends JpaRepository<CompraProducto, Long> {
    public List<CompraProducto> findByComprobante_IdComprobante(Long idComprobante);

    // El último precio de cada producto
    @Query(value = "SELECT DISTINCT ON (cp.id_producto) cp.id_producto, ROUND(cp.importe / cp.cantidad, 5), c.fecha, " +
            "COALESCE(pr.razon_social, c.emisor_nombre) FROM compra_producto cp " +
            "JOIN comprobante c ON c.id_comprobante = cp.id_comprobante " +
            "LEFT JOIN proveedor pr ON pr.id_proveedor = c.id_proveedor " +
            "WHERE cp.importe > 0 AND cp.cantidad > 0 " +
            "ORDER BY cp.id_producto, c.fecha DESC, cp.id_compra_producto DESC", nativeQuery = true)
    public List<Object[]> ultimosPrecios();

    // Lo que costó cada producto en cada compra, de la más antigua a la más nueva
    @Query(value = "SELECT cp.id_producto, ROUND(SUM(cp.importe) / SUM(cp.cantidad), 5), c.fecha, " +
            "COALESCE(pr.razon_social, c.emisor_nombre) AS tienda FROM compra_producto cp " +
            "JOIN comprobante c ON c.id_comprobante = cp.id_comprobante " +
            "LEFT JOIN proveedor pr ON pr.id_proveedor = c.id_proveedor " +
            "WHERE cp.importe > 0 AND cp.cantidad > 0 AND c.fecha >= :desde " +
            "GROUP BY cp.id_producto, c.id_comprobante, c.fecha, tienda ORDER BY c.fecha, c.id_comprobante", nativeQuery = true)
    public List<Object[]> historialPrecios(@Param("desde") LocalDate desde);

    // Productos de una lista que ya subieron a la despensa con algún comprobante
    @Query("SELECT DISTINCT cp.producto.idProducto FROM CompraProducto cp WHERE cp.comprobante.listaCompra.idLista = :idLista")
    public List<Long> yaIngresados(@Param("idLista") Long idLista);
}
