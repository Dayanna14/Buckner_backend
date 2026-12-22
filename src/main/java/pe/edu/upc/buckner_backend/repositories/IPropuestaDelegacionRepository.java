package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.PropuestaDelegacion;

import java.util.List;

@Repository
public interface IPropuestaDelegacionRepository extends JpaRepository<PropuestaDelegacion, Long> {

    public List<PropuestaDelegacion> findByEstadoIgnoreCaseOrderByFechaPropuestaDesc(String estado);

    public boolean existsByEstadoIgnoreCase(String estado);

    // Beneficiarias elegibles para delegada (HU-009): cuenta activa, rol USUARIA, inducción completa,
    // sin egreso cumplido y sin un período PROGRAMADA o ACTIVA. Devuelve id, apodo, veces que ya fue delegada
    // y si es prioritaria: la "ronda actual" son las que tienen menos períodos (CA-HU010-03 y 04).
    @Query(value = "SELECT q.id, q.apodo, q.veces, q.veces = MIN(q.veces) OVER () AS prioritaria FROM ( " +
            "  SELECT u.id, u.apodo, " +
            "    (SELECT COUNT(p.id_periodo) FROM periodo_delegada p " +
            "     WHERE p.id_usuario = u.id AND p.estado IN ('ACTIVA', 'FINALIZADA', 'ANTICIPADA')) AS veces " +
            "  FROM users u " +
            "  WHERE u.enabled = true " +
            "  AND u.induccion_completa = true " +
            "  AND (u.fecha_egreso IS NULL OR u.fecha_egreso > CURRENT_DATE) " +
            "  AND EXISTS (SELECT 1 FROM roles r WHERE r.user_id = u.id AND r.rol = 'USUARIA') " +
            "  AND NOT EXISTS (SELECT 1 FROM periodo_delegada p2 " +
            "     WHERE p2.id_usuario = u.id AND p2.estado IN ('PROGRAMADA', 'ACTIVA')) " +
            ") q ORDER BY q.apodo", nativeQuery = true)
    public List<Object[]> listarElegibles();
}
