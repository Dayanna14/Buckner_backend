package pe.edu.upc.buckner_backend.servicesimplements;

import java.time.LocalDate;
import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.RendicionCompra;
import pe.edu.upc.buckner_backend.repositories.IRendicionCompraRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IRendicionCompraService;

import java.util.List;
import java.util.Optional;

@Service
public class RendicionCompraServiceImplement implements IRendicionCompraService {

    private final IRendicionCompraRepository rcR;

    public RendicionCompraServiceImplement(IRendicionCompraRepository rcR) {
        this.rcR = rcR;
    }

    @Override
    public void insert(RendicionCompra rendicionCompra) {
        rcR.save(rendicionCompra);
    }

    @Override
    public List<RendicionCompra> list() {
        return rcR.findAll();
    }

    @Override
    public void update(RendicionCompra rendicionCompra) {
        rcR.save(rendicionCompra);
    }

    @Override
    public void delete(Long id) {
        rcR.deleteById(id);
    }

    @Override
    public Optional<RendicionCompra> listId(Long id) {
        return rcR.findById(id);
    }

    @Override
    public List<RendicionCompra> listarPorEstado(String estado) {
        return rcR.findByEstadoIgnoreCase(estado);
    }

    @Override
    public boolean existePorLista(Long idLista) {
        return rcR.existsByLista_IdLista(idLista);
    }

    @Override
    public List<Object[]> listarPendientesODiferencias() {
        return rcR.listarPendientesODiferencias();
    }
}
