package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.RevisionItem;

import java.util.List;
import java.util.Optional;

public interface IRevisionItemService {
    // CRUD
    public void insert(RevisionItem revisionItem);
    public List<RevisionItem> list();
    public void delete(Long id);
    public Optional<RevisionItem> listId(Long id);
    public void update(RevisionItem revisionItem);

    // Métodos personalizados
    public List<RevisionItem> listarPorEntrega(Long idEntrega);
    public List<RevisionItem> listarNoCumplidosPorEntrega(Long idEntrega);

    public List<String> obligatoriosSinCumplir(Long idEntrega, Long idTurno);
}
