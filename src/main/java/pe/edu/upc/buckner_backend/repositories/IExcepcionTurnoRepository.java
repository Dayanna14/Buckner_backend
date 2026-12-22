package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.ExcepcionTurno;

import java.util.List;

@Repository
public interface IExcepcionTurnoRepository extends JpaRepository<ExcepcionTurno, Long> {
    public List<ExcepcionTurno> findByTurno_IdTurno(Long idTurno);
    public List<ExcepcionTurno> findByEstadoIgnoreCase(String estado);

    // ¿El turno tiene una excepción en ese estado? (p. ej. APROBADA para entregar fuera de plazo)
    public boolean existsByTurno_IdTurnoAndEstado(Long idTurno, String estado);

    // CA-HU072-08: excepción APROBADA con sustituta (la responsable efectiva del turno)
    public List<ExcepcionTurno> findByTurno_IdTurnoAndEstadoAndSustitutaIsNotNull(Long idTurno, String estado);
}
