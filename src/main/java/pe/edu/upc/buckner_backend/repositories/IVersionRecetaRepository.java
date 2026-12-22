package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.VersionReceta;

import java.util.List;
import java.util.Optional;

@Repository
public interface IVersionRecetaRepository extends JpaRepository<VersionReceta, Long> {
    public List<VersionReceta> findByPlato_IdPlatoOrderByVersionDesc(Long idPlato);
    public Optional<VersionReceta> findFirstByPlato_IdPlatoAndEstadoOrderByVersionDesc(Long idPlato, String estado);
    public boolean existsByPlato_IdPlatoAndVersion(Long idPlato, Integer version);
    public boolean existsByPlato_IdPlatoAndVersionAndIdVersionNot(Long idPlato, Integer version, Long idVersion);
    public List<VersionReceta> findByPlato_IdPlatoAndEstado(Long idPlato, String estado);
}
