package pe.edu.upc.buckner_backend.servicesimplements;


import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.ListaCompra;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IListaCompraRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IListaCompraService;

import java.util.List;

@Service
public class ListaCompraServiceImplement implements IListaCompraService {
    private final IListaCompraRepository repo;

    public ListaCompraServiceImplement(IListaCompraRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<ListaCompra> list() {
        return repo.findAll();
    }

    @Override
    public ListaCompra listId(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ListaCompra no encontrado: " + id));
    }

    @Override
    public ListaCompra insert(ListaCompra listaCompra) {
        return repo.save(listaCompra);
    }

    @Override
    public ListaCompra update(ListaCompra listaCompra) {
        listId(listaCompra.getIdLista());
        return repo.save(listaCompra);
    }

    @Override
    public void delete(int id) {
        listId(id);
        repo.deleteById(id);
    }

    @Override
    public List<ListaCompra> listarPorTipo(String tipo) {
        return repo.findByTipoOrderByFechaDesc(tipo);
    }
}
