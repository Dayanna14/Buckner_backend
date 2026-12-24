package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.PendienteCasa;

import java.util.List;

@Repository
public interface IPendienteCasaRepository extends JpaRepository<PendienteCasa, Long> {
    public List<PendienteCasa> findByEstadoOrderByFechaDesc(String estado);
    public List<PendienteCasa> findTop100ByOrderByFechaDesc();
}
