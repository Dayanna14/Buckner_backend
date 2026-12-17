package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.ReporteDespensa;

import java.util.List;

@Repository
public interface IReporteDespensaRepository extends JpaRepository<ReporteDespensa, Long> {
    public List<ReporteDespensa> findByTipoIgnoreCase(String tipo);
}