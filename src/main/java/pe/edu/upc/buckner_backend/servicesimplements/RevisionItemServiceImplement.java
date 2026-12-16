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
    private final IRevisionItemRepository rR;

    public RevisionItemServiceImplement(IRevisionItemRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(RevisionItem revisionItem) {
        rR.save(revisionItem);
    }

    @Override
    public List<RevisionItem> list() {
        return rR.findAll();
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<RevisionItem> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public void update(RevisionItem revisionItem) {
        rR.save(revisionItem);
    }

    @Override
    public List<RevisionItem> listarPorEntrega(Long idEntrega) {
        return rR.findByEntrega_IdEntrega(idEntrega);
    }

    @Override
    public List<RevisionItem> listarNoCumplidosPorEntrega(Long idEntrega) {
        return rR.findByEntrega_IdEntregaAndCumplidoFalse(idEntrega);
    }
}