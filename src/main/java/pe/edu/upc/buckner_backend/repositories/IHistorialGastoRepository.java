package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.HistorialGasto;

import java.util.List;

@Repository
public interface IHistorialGastoRepository extends JpaRepository<HistorialGasto, Long> {
    public List<HistorialGasto> findByGasto_IdGastoOrderByFechaAsc(Long idGasto);
}
