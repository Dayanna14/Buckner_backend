package pe.edu.upc.buckner_backend.repositories;

import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Aviso;

import java.util.List;

@Repository
public interface IAvisoRepository extends JpaRepository<Aviso, Long> {
    public List<Aviso> findByActivoTrue();
    public List<Aviso> findByTipoIgnoreCase(String tipo);

    // HU-078: avisos por rango de fechas y autora; los retirados solo se incluyen si se piden
    @Query(value = "SELECT a.* FROM aviso a " +
            "WHERE (CAST(:inicio AS date) IS NULL OR CAST(a.fecha_publicacion AS date) >= CAST(:inicio AS date)) " +
            "AND (CAST(:fin AS date) IS NULL OR CAST(a.fecha_publicacion AS date) <= CAST(:fin AS date)) " +
            "AND (CAST(:idAutora AS bigint) IS NULL OR a.id_usuario = CAST(:idAutora AS bigint)) " +
            "AND (:incluirRetirados = true OR a.activo = true) " +
            "ORDER BY a.fecha_publicacion DESC", nativeQuery = true)
    public List<Aviso> buscar(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin,
                              @Param("idAutora") Long idAutora, @Param("incluirRetirados") boolean incluirRetirados);
}
