package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Turno;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ITurnoRepository extends JpaRepository<Turno, Long> {
    public List<Turno> findByUser_IdOrderByFechaProgramadaDesc(Long idUsuario);
    public List<Turno> findByTipoActividadIgnoreCaseOrderByFechaProgramadaDesc(String tipoActividad);
    public List<Turno> findByEstadoIgnoreCaseOrderByFechaProgramadaAsc(String estado);
    public List<Turno> findByFechaProgramadaBetweenOrderByFechaProgramadaAsc(LocalDate inicio, LocalDate fin);

    @Query(value = "SELECT u.apodo, COUNT(t.id_turno) " +
            "FROM users u LEFT JOIN turno t ON u.id = t.id_usuario " +
            "WHERE u.enabled = true " +
            "GROUP BY u.apodo " +
            "ORDER BY COUNT(t.id_turno) ASC, u.apodo ASC", nativeQuery = true)
    public List<Object[]> contarTurnosPorUsuaria();
}