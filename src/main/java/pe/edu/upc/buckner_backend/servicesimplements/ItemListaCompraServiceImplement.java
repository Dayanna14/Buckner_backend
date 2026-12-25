package pe.edu.upc.buckner_backend.servicesimplements;


import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.ItemListaCompra;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IItemListaCompraRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IItemListaCompraService;

import java.util.List;
import java.util.Optional;

@Service
public class ItemListaCompraServiceImplement implements IItemListaCompraService {
    private final IItemListaCompraRepository ilcR;

    public ItemListaCompraServiceImplement(IItemListaCompraRepository ilcR) {
        this.ilcR = ilcR;
    }

    @Override
    public void insert(ItemListaCompra item) {
        ilcR.save(item);
    }

    @Override
    public List<ItemListaCompra> list() {
        return ilcR.findAll();
    }

    @Override
    public void delete(Long id) {
        ilcR.deleteById(id);
    }

    @Override
    public Optional<ItemListaCompra> listId(Long id) {
        return ilcR.findById(id);
    }

    @Override
    public void update(ItemListaCompra item) {
        ilcR.save(item);
    }

    @Override
    public List<ItemListaCompra> listarPorLista(Long idLista) {
        return ilcR.findByListaCompra_IdLista(idLista);
    }

    @Override
    public boolean existeProductoEnLista(Long idLista, Long idProducto, Long idItemExcluido) {
        return idItemExcluido == null
                ? ilcR.existsByListaCompra_IdListaAndProducto_IdProducto(idLista, idProducto)
                : ilcR.existsByListaCompra_IdListaAndProducto_IdProductoAndIdItemNot(idLista, idProducto, idItemExcluido);
    }

    @Override
    public List<ItemListaCompra> pendientesPersonales(Long idProducto) {
        return ilcR.pendientesPersonales(idProducto);
    }
}
