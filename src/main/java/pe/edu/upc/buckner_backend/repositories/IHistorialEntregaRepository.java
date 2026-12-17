package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.HistorialEntrega;

import java.util.List;

@Repository
public interface IHistorialEntregaRepository extends JpaRepository<HistorialEntrega, Long> {
    public List<HistorialEntrega> findByEntrega_IdEntregaOrderByFechaAsc(Long idEntrega);
}
