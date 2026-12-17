package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.PropuestaDelegacion;

import java.util.List;

@Repository
public interface IPropuestaDelegacionRepository extends JpaRepository<PropuestaDelegacion, Long> {
    public List<PropuestaDelegacion> findByEstadoIgnoreCase(String estado);
}
