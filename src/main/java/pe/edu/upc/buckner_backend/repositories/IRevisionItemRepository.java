package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.RevisionItem;

import java.util.List;

@Repository
public interface IRevisionItemRepository extends JpaRepository<RevisionItem, Long> {
    public List<RevisionItem> findByEntrega_IdEntrega(Long idEntrega);
    public List<RevisionItem> findByEntrega_IdEntregaAndCumplidoFalse(Long idEntrega);

    // Ítems obligatorios de la zona del turno (o de las zonas de su grupo) que no están marcados como cumplidos
    @Query(value = "SELECT i.descripcion FROM item_revision_zona i " +
            "JOIN turno t ON t.id_turno = :idTurno " +
            "WHERE i.activo = true AND i.obligatorio = true " +
            "AND (i.id_zona = t.id_zona OR (t.id_zona IS NULL AND i.id_zona IN " +
            "     (SELECT gz.id_zona FROM grupo_limpieza_zona gz WHERE gz.id_grupo = t.id_grupo_limpieza))) " +
            "AND NOT EXISTS (SELECT 1 FROM revision_item r WHERE r.id_entrega = :idEntrega AND r.id_item = i.id_item AND r.cumplido = true) " +
            "ORDER BY i.descripcion", nativeQuery = true)
    public List<String> obligatoriosSinCumplir(@Param("idEntrega") Long idEntrega, @Param("idTurno") Long idTurno);
}
