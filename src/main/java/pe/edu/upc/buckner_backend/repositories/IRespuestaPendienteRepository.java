package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.RespuestaPendiente;

import java.util.List;
import java.util.Optional;

@Repository
public interface IRespuestaPendienteRepository extends JpaRepository<RespuestaPendiente, Long> {
    public List<RespuestaPendiente> findByPendiente_IdPendienteOrderByUsuario_Apodo(Long idPendiente);
    public Optional<RespuestaPendiente> findByPendiente_IdPendienteAndUsuario_Id(Long idPendiente, Long idUsuario);

    // Lo que una usuaria todavía no responde
    public List<RespuestaPendiente> findByUsuario_IdAndRespuestaIsNullAndPendiente_EstadoOrderByPendiente_FechaAsc(Long idUsuario, String estado);
}
