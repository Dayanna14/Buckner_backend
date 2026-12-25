package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.ItemListaCompra;

import java.util.List;
import java.util.Optional;

public interface IItemListaCompraService {
    // CRUD
    public void insert(ItemListaCompra item);
    public List<ItemListaCompra> list();
    public void delete(Long id);
    public Optional<ItemListaCompra> listId(Long id);
    public void update(ItemListaCompra item);
    public List<ItemListaCompra> listarPorLista(Long idLista);
    public boolean existeProductoEnLista(Long idLista, Long idProducto, Long idItemExcluido);

    public List<ItemListaCompra> pendientesPersonales(Long idProducto);
}
