package pe.edu.upc.buckner_backend.repositories;

import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.MenuSemanal;

import java.util.List;

@Repository
public interface IMenuSemanalRepository extends JpaRepository<MenuSemanal, Long> {
    public List<MenuSemanal> findByEstadoIgnoreCase(String estado);

    // No puede haber dos menús semanales con fechas que se crucen
    public boolean existsByFechaInicioLessThanEqualAndFechaFinGreaterThanEqualAndIdMenuSemanalNot(LocalDate fin, LocalDate inicio, Long idMenuSemanal);
}
