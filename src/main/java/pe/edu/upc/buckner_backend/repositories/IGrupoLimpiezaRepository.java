package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.GrupoLimpieza;

import java.util.List;

@Repository
public interface IGrupoLimpiezaRepository extends JpaRepository<GrupoLimpieza, Long> {
    public List<GrupoLimpieza> findByFechaFinIsNullOrderByNombreAsc();

    // Grupos vigentes en una fecha (CA-HU022-07: los de períodos anteriores se conservan con su fecha_fin)
    @Query(value = "SELECT g.* FROM grupo_limpieza g WHERE g.fecha_inicio <= :fecha " +
            "AND (g.fecha_fin IS NULL OR g.fecha_fin >= :fecha) ORDER BY g.id_grupo", nativeQuery = true)
    public List<GrupoLimpieza> vigentesEn(@Param("fecha") LocalDate fecha);
}
