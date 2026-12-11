package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.RevisionItem;

import java.util.List;

public interface IRevisionItemService {
    // CRUD
    List<RevisionItem> list();
    RevisionItem listId(int id);
    RevisionItem insert(RevisionItem revisionItem);
    RevisionItem update(RevisionItem revisionItem);
    void delete(int id);

    // Consultas propias
    List<RevisionItem> listarPorEntrega(int idEntrega);
}
