package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.SeguimientoInduccion;

import java.util.List;

@Repository
public interface ISeguimientoInduccionRepository extends JpaRepository<SeguimientoInduccion, Long> {
    public List<SeguimientoInduccion> findByUsuario_IdOrderByFechaAsc(Long idUsuario);
}
