package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.EntregaLimpieza;

import java.util.List;

@Repository
public interface IEntregaLimpiezaRepository extends JpaRepository<EntregaLimpieza, Long> {
    public List<EntregaLimpieza> findByTurno_IdTurnoOrderByFechaEntregaDesc(Long idTurno);
    public List<EntregaLimpieza> findByEstadoRevisionIgnoreCaseOrderByFechaEntregaAsc(String estadoRevision);
    public List<EntregaLimpieza> findByTurno_User_IdOrderByFechaEntregaDesc(Long idUsuario);

    @Query(value = "SELECT z.nombre, COUNT(e.id_entrega) " +
            "FROM zona z LEFT JOIN turno t ON z.id_zona = t.id_zona " +
            "LEFT JOIN entrega_limpieza e ON t.id_turno = e.id_turno " +
            "GROUP BY z.nombre " +
            "ORDER BY COUNT(e.id_entrega) DESC", nativeQuery = true)
    public List<Object[]> contarEntregasPorZona();
}