package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.AprobacionReporte;

import java.util.List;

@Repository
public interface IAprobacionReporteRepository extends JpaRepository<AprobacionReporte, Long> {
    public List<AprobacionReporte> findByReporte_IdReporte(Long idReporte);
}
