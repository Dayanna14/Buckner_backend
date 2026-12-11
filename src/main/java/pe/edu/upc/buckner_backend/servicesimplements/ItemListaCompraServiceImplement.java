package pe.edu.upc.buckner_backend.servicesimplements;


import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.ItemListaCompra;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IItemListaCompraRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IItemListaCompraService;

import java.util.List;

@Service
public class ItemListaCompraServiceImplement implements IItemListaCompraService {
    private final IItemListaCompraRepository repo;

    public ItemListaCompraServiceImplement(IItemListaCompraRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<ItemListaCompra> list() {
        return repo.findAll();
    }

    @Override
    public ItemListaCompra listId(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ItemListaCompra no encontrado: " + id));
    }

    @Override
    public ItemListaCompra insert(ItemListaCompra itemListaCompra) {
        return repo.save(itemListaCompra);
    }

    @Override
    public ItemListaCompra update(ItemListaCompra itemListaCompra) {
        listId(itemListaCompra.getIdItem());
        return repo.save(itemListaCompra);
    }

    @Override
    public void delete(int id) {
        listId(id);
        repo.deleteById(id);
    }

    @Override
    public List<ItemListaCompra> listarPorLista(int idLista) {
        return repo.findByListaIdLista(idLista);
    }
}