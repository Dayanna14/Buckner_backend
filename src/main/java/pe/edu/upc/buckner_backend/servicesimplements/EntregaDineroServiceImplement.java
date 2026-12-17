package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.EntregaDinero;
import pe.edu.upc.buckner_backend.repositories.IEntregaDineroRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IEntregaDineroService;

import java.util.List;
import java.util.Optional;

@Service
public class EntregaDineroServiceImplement implements IEntregaDineroService {

    private final IEntregaDineroRepository rR;

    public EntregaDineroServiceImplement(IEntregaDineroRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(EntregaDinero entregaDinero) {
        rR.save(entregaDinero);
    }

    @Override
    public List<EntregaDinero> list() {
        return rR.findAll();
    }

    @Override
    public void update(EntregaDinero entregaDinero) {
        rR.save(entregaDinero);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<EntregaDinero> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<EntregaDinero> listarPorLista(Long idLista) {
        return rR.findByLista_IdLista(idLista);
    }
}
