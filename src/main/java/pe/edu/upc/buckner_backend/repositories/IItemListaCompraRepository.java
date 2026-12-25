package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.ItemListaCompra;

import java.util.List;

@Repository
public interface IItemListaCompraRepository extends JpaRepository<ItemListaCompra, Long> {
    public List<ItemListaCompra> findByListaCompra_IdLista(Long idLista);
    public boolean existsByListaCompra_IdListaAndProducto_IdProducto(Long idLista, Long idProducto);
    public boolean existsByListaCompra_IdListaAndProducto_IdProductoAndIdItemNot(Long idLista, Long idProducto, Long idItem);

    // Lo que las chicas todavía esperan de un producto en sus listas de aseo abiertas
    @Query("SELECT i FROM ItemListaCompra i WHERE i.producto.idProducto = :idProducto AND i.estado = 'PENDIENTE' " +
            "AND i.listaCompra.cerrada = false AND UPPER(i.listaCompra.tipo) = 'PERSONAL' ORDER BY i.listaCompra.fecha, i.idItem")
    public List<ItemListaCompra> pendientesPersonales(@Param("idProducto") Long idProducto);
}
