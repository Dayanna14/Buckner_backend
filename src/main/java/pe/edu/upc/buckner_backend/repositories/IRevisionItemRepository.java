package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.RevisionItem;

import java.util.List;

@Repository
public interface IRevisionItemRepository extends JpaRepository<RevisionItem, Long> {
    public List<RevisionItem> findByEntrega_IdEntrega(Long idEntrega);
    public List<RevisionItem> findByEntrega_IdEntregaAndCumplidoFalse(Long idEntrega);
}
