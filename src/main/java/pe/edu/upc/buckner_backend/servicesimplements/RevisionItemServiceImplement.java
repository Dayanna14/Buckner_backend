package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.RevisionItem;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IRevisionItemRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IRevisionItemService;

import java.util.List;
import java.util.Optional;

@Service
public class RevisionItemServiceImplement implements IRevisionItemService {
    private final IRevisionItemRepository riR;

    public RevisionItemServiceImplement(IRevisionItemRepository riR) {
        this.riR = riR;
    }

    @Override
    public void insert(RevisionItem revisionItem) {
        riR.save(revisionItem);
    }

    @Override
    public List<RevisionItem> list() {
        return riR.findAll();
    }

    @Override
    public void delete(Long id) {
        riR.deleteById(id);
    }

    @Override
    public Optional<RevisionItem> listId(Long id) {
        return riR.findById(id);
    }

    @Override
    public void update(RevisionItem revisionItem) {
        riR.save(revisionItem);
    }

    @Override
    public List<RevisionItem> listarPorEntrega(Long idEntrega) {
        return riR.findByEntrega_IdEntrega(idEntrega);
    }

    @Override
    public List<RevisionItem> listarNoCumplidosPorEntrega(Long idEntrega) {
        return riR.findByEntrega_IdEntregaAndCumplidoFalse(idEntrega);
    }

    @Override
    public List<String> obligatoriosSinCumplir(Long idEntrega, Long idTurno) {
        return riR.obligatoriosSinCumplir(idEntrega, idTurno);
    }
}
