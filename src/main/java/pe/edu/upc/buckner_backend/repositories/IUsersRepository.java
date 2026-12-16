package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Users;


import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface IUsersRepository extends JpaRepository<Users, Long> {

    Optional<Users> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    // Solo las cuentas activas, ordenadas por apodo
    List<Users> findByEnabledTrueOrderByApodo();

    // Buscar por apodo (sin importar mayúsculas)
    List<Users> findByApodoContainingIgnoreCaseOrderByApodo(String apodo);

    // Beneficiarias activas ordenadas alfabéticamente por apodo
    @Query("""
        SELECT DISTINCT u
        FROM Users u
        JOIN u.roles r
        WHERE u.enabled = true
          AND r.rol = 'USUARIA'
        ORDER BY u.apodo
    """)
    List<Users> findBeneficiariasActivas();


    // Beneficiarias activas ordenadas por fecha de ingreso (útil para turnos y rotaciones iniciales)
    @Query("""
        SELECT DISTINCT u
        FROM Users u
        JOIN u.roles r
        WHERE u.enabled = true
          AND r.rol = 'USUARIA'
        ORDER BY u.fechaIngreso ASC, u.apodo ASC
    """)
    List<Users> findBeneficiariasActivasPorIngreso();

    // Beneficiarias activas que aún no completan su inducción
    List<Users> findByEnabledTrueAndInduccionCompletaFalseOrderByFechaIngresoAsc();

    // Cuentas activas cuya fecha de egreso ya llegó o venció (para desactivación automática)
    List<Users> findByEnabledTrueAndFechaEgresoLessThanEqual(LocalDate fecha);
}
