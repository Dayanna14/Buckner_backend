package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.ReporteMensual;

import java.util.List;

@Repository
public interface IReporteMensualRepository extends JpaRepository<ReporteMensual, Long> {
    public List<ReporteMensual> findByMesOrderByVersionDesc(String mes);

    // Si el reporte del mes ya está APROBADO, sus gastos no se tocan
    public boolean existsByMesAndEstado(String mes, String estado);
}
