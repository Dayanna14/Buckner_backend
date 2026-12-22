package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Notificacion;

import java.util.List;

@Repository
public interface INotificacionRepository extends JpaRepository<Notificacion, Long> {
    public List<Notificacion> findByUsuario_IdAndLeidaFalseOrderByFechaDesc(Long idUsuario);

    // Evita mensajes duplicados cuando un proceso se ejecuta dos veces (CA-HU030-08, CA-HU041-06, CA-HU072-07)
    public boolean existsByUsuario_IdAndTipoAndIdEvento(Long idUsuario, String tipo, Long idEvento);
}
