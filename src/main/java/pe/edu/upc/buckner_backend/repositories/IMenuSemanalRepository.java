package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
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

    // HU-040: menús por mes (yyyy-MM) y/o por nombre de plato; los dos filtros son opcionales
    @Query(value = "SELECT DISTINCT m.* FROM menu_semanal m " +
            "LEFT JOIN plato_menu pm ON pm.id_menu = m.id_menu_semanal " +
            "LEFT JOIN version_receta v ON v.id_version = pm.id_version " +
            "LEFT JOIN plato p ON p.id_plato = v.id_plato " +
            "WHERE (CAST(:mes AS varchar) IS NULL OR TO_CHAR(m.fecha_inicio, 'YYYY-MM') = :mes OR TO_CHAR(m.fecha_fin, 'YYYY-MM') = :mes) " +
            "AND (CAST(:plato AS varchar) IS NULL OR UPPER(p.nombre) LIKE UPPER(CONCAT('%', CAST(:plato AS varchar), '%'))) " +
            "ORDER BY m.fecha_inicio DESC", nativeQuery = true)
    public List<MenuSemanal> buscar(@Param("mes") String mes, @Param("plato") String plato);
}
