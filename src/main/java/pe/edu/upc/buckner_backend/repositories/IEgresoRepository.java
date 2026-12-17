package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Egreso;

import java.util.List;

@Repository
public interface IEgresoRepository extends JpaRepository<Egreso, Long> {
    public List<Egreso> findByEstadoIgnoreCase(String estado);
}
