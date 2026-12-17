package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.DevolucionDinero;

import java.util.List;

@Repository
public interface IDevolucionDineroRepository extends JpaRepository<DevolucionDinero, Long> {
    public List<DevolucionDinero> findByRendicion_IdRendicion(Long idRendicion);
}
