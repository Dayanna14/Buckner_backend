package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.RevisionItem;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IRevisionItemRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IRevisionItemService;

import java.util.List;

@Service
public class RevisionItemServiceImplement implements IRevisionItemService {
    private final IRevisionItemRepository repo;

    public RevisionItemServiceImplement(IRevisionItemRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<RevisionItem> list() {
        return repo.findAll();
    }

    @Override
    public RevisionItem listId(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RevisionItem no encontrado: " + id));
    }

    @Override
    public RevisionItem insert(RevisionItem revisionItem) {
        return repo.save(revisionItem);
    }

    @Override
    public RevisionItem update(RevisionItem revisionItem) {
        listId(revisionItem.getIdRevision());
        return repo.save(revisionItem);
    }

    @Override
    public void delete(int id) {
        listId(id);
        repo.deleteById(id);
    }

    @Override
    public List<RevisionItem> listarPorEntrega(int idEntrega) {
        return repo.findByEntregaIdEntrega(idEntrega);
    }
}