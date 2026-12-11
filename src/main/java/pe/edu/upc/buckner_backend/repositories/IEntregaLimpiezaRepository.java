package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.EntregaLimpieza;

import java.util.List;

@Repository
public interface IEntregaLimpiezaRepository extends JpaRepository<EntregaLimpieza, Integer> {
    // Zonas que me toca revisar
    List<EntregaLimpieza> findByReceptoraIdAndEstado(Long idReceptora, String estado);

    // Historial de un turno de zona (para contar los intentos)
    List<EntregaLimpieza> findByTurnoIdTurnoOrderByIntento(int idTurno);

    // Desacuerdos para admin: 2 o más rechazos y sin resolver
    @Query(value = "SELECT e.id_turno, COUNT(*) AS rechazos FROM entrega_limpieza e " +
            "WHERE e.estado = 'RECHAZADA' AND e.id_turno NOT IN " +
            "(SELECT id_turno FROM entrega_limpieza WHERE estado IN ('ACEPTADA', 'RESUELTA_ADMIN')) " +
            "GROUP BY e.id_turno HAVING COUNT(*) >= 2", nativeQuery = true)
    List< Object[]> desacuerdos();
}