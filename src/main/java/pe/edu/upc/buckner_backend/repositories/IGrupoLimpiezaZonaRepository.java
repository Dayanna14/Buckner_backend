package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.GrupoLimpiezaZona;

import java.util.List;

@Repository
public interface IGrupoLimpiezaZonaRepository extends JpaRepository<GrupoLimpiezaZona, Long> {
    public List<GrupoLimpiezaZona> findByGrupo_IdGrupo(Long idGrupo);
    public boolean existsByGrupo_IdGrupoAndZona_IdZona(Long idGrupo, Long idZona);
}
