package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.RendicionCompra;
import pe.edu.upc.buckner_backend.repositories.IRendicionCompraRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IRendicionCompraService;

import java.util.List;
import java.util.Optional;

@Service
public class RendicionCompraServiceImplement implements IRendicionCompraService {

    private final IRendicionCompraRepository rR;

    public RendicionCompraServiceImplement(IRendicionCompraRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(RendicionCompra rendicionCompra) {
        rR.save(rendicionCompra);
    }

    @Override
    public List<RendicionCompra> list() {
        return rR.findAll();
    }

    @Override
    public void update(RendicionCompra rendicionCompra) {
        rR.save(rendicionCompra);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<RendicionCompra> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<RendicionCompra> listarPorEstado(String estado) {
        return rR.findByEstadoIgnoreCase(estado);
    }

    @Override
    public boolean existePorLista(Long idLista) {
        return rR.existsByLista_IdLista(idLista);
    }
}
