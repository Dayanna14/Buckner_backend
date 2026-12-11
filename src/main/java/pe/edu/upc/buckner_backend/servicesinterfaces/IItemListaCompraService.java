package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.ItemListaCompra;

import java.util.List;

public interface IItemListaCompraService {
    // CRUD
    List<ItemListaCompra> list();
    ItemListaCompra listId(int id);
    ItemListaCompra insert(ItemListaCompra itemListaCompra);
    ItemListaCompra update(ItemListaCompra itemListaCompra);
    void delete(int id);

    // Consultas propias
    List<ItemListaCompra> listarPorLista(int idLista);
}
