package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.GrupoLimpiezaZona;

import java.util.List;

@Repository
public interface IGrupoLimpiezaZonaRepository extends JpaRepository<GrupoLimpiezaZona, Long> {
    public List<GrupoLimpiezaZona> findByGrupo_IdGrupo(Long idGrupo);
    public boolean existsByGrupo_IdGrupoAndZona_IdZona(Long idGrupo, Long idZona);

    // ¿El grupo ya tiene otras zonas?
    public boolean existsByGrupo_IdGrupoAndIdGrupoZonaNot(Long idGrupo, Long idGrupoZona);

    // Zonas del grupo que no se pueden agrupar
    @Query(value = "SELECT z.nombre FROM grupo_limpieza_zona gz JOIN zona z ON z.id_zona = gz.id_zona " +
            "WHERE gz.id_grupo = :idGrupo AND gz.id_grupo_zona <> :idExcluido AND z.agrupable = false", nativeQuery = true)
    public List<String> zonasNoAgrupables(@Param("idGrupo") Long idGrupo, @Param("idExcluido") Long idExcluido);

    // Zonas del grupo marcadas como no compatibles con la zona nueva (en cualquiera de los dos sentidos)
    @Query(value = "SELECT z.nombre FROM grupo_limpieza_zona gz JOIN zona z ON z.id_zona = gz.id_zona " +
            "WHERE gz.id_grupo = :idGrupo AND gz.id_grupo_zona <> :idExcluido " +
            "AND EXISTS (SELECT 1 FROM compatibilidad_zona c WHERE c.permitida = false " +
            "  AND ((c.id_zona_origen = :idZona AND c.id_zona_destino = z.id_zona) " +
            "    OR (c.id_zona_origen = z.id_zona AND c.id_zona_destino = :idZona)))", nativeQuery = true)
    public List<String> zonasIncompatibles(@Param("idGrupo") Long idGrupo, @Param("idZona") Long idZona,
                                           @Param("idExcluido") Long idExcluido);
}
