package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.SuscripcionPush;

import java.util.List;
import java.util.Optional;

@Repository
public interface ISuscripcionPushRepository extends JpaRepository<SuscripcionPush, Long> {
    public List<SuscripcionPush> findByUsuario_Id(Long idUsuario);
    public Optional<SuscripcionPush> findByEndpoint(String endpoint);
}
