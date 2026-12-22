package pe.edu.upc.buckner_backend.servicesimplements;

import java.time.LocalDate;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.EntregaDinero;
import pe.edu.upc.buckner_backend.repositories.IEntregaDineroRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IEntregaDineroService;

import java.util.List;
import java.util.Optional;

@Service
public class EntregaDineroServiceImplement implements IEntregaDineroService {

    private final IEntregaDineroRepository edR;

    public EntregaDineroServiceImplement(IEntregaDineroRepository edR) {
        this.edR = edR;
    }

    @Override
    public void insert(EntregaDinero entregaDinero) {
        edR.save(entregaDinero);
    }

    @Override
    public List<EntregaDinero> list() {
        return edR.findAll();
    }

    @Override
    public void update(EntregaDinero entregaDinero) {
        edR.save(entregaDinero);
    }

    @Override
    public void delete(Long id) {
        edR.deleteById(id);
    }

    @Override
    public Optional<EntregaDinero> listId(Long id) {
        return edR.findById(id);
    }

    @Override
    public List<EntregaDinero> listarPorLista(Long idLista) {
        return edR.findByLista_IdLista(idLista);
    }

    @Override
    public BigDecimal sumarPorLista(Long idLista) {
        return edR.sumarPorLista(idLista);
    }

    @Override
    public boolean existeDuplicada(Long idLista, Long idRecibidoPor, BigDecimal monto, LocalDate dia) {
        return edR.existeDuplicada(idLista, idRecibidoPor, monto, dia);
    }
}
