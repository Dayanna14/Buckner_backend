package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.HistorialAviso;

import java.util.List;

@Repository
public interface IHistorialAvisoRepository extends JpaRepository<HistorialAviso, Long> {
    public List<HistorialAviso> findByAviso_IdAvisoOrderByFechaAsc(Long idAviso);
}
