package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.ItemListaCompra;

import java.util.List;

@Repository
public interface IItemListaCompraRepository extends JpaRepository<ItemListaCompra, Long> {
    public List<ItemListaCompra> findByListaCompra_IdLista(Long idLista);
    public boolean existsByListaCompra_IdListaAndProducto_IdProducto(Long idLista, Long idProducto);
    public boolean existsByListaCompra_IdListaAndProducto_IdProductoAndIdItemNot(Long idLista, Long idProducto, Long idItem);
}
