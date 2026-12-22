package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.CargoInstitucional;

import java.util.List;

@Repository
public interface ICargoInstitucionalRepository extends JpaRepository<CargoInstitucional, Long> {
    public List<CargoInstitucional> findByUsuario_Id(Long idUsuario);

    // La misma usuaria no puede tener dos veces el mismo cargo en fechas que se cruzan (fin null = sigue vigente)
    @Query(value = "SELECT COUNT(c.id_cargo) > 0 FROM cargo_institucional c " +
            "WHERE c.id_usuario = :idUsuario AND UPPER(c.nombre_cargo) = UPPER(:nombreCargo) " +
            "AND c.id_cargo <> :idExcluido " +
            "AND c.fecha_inicio <= COALESCE(CAST(:fin AS date), DATE '9999-12-31') " +
            "AND (c.fecha_fin IS NULL OR c.fecha_fin >= :inicio)", nativeQuery = true)
    public boolean existeCruce(@Param("idUsuario") Long idUsuario, @Param("nombreCargo") String nombreCargo,
                               @Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin,
                               @Param("idExcluido") Long idExcluido);
}
