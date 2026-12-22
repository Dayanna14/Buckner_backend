package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.ParticipacionActividad;

import java.util.List;

@Repository
public interface IParticipacionActividadRepository extends JpaRepository<ParticipacionActividad, Long> {

    public List<ParticipacionActividad> findByUser_Id(Long idUsuario);

    public List<ParticipacionActividad> findByTipoActividadIgnoreCaseAndActivaTrueAndUser_EnabledTrue(String tipoActividad);

    public boolean existsByUser_IdAndTipoActividadIgnoreCase(Long idUsuario, String tipoActividad);

    // ¿Tiene participación ACTIVA en esa actividad?
    public boolean existsByUser_IdAndTipoActividadIgnoreCaseAndActivaTrue(Long idUsuario, String tipoActividad);
}
