package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Users;


import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface IUsersRepository extends JpaRepository<Users, Long> {

    public Optional<Users> findByUsername(String username);

    public boolean existsByUsername(String username);

    public boolean existsByEmail(String email);

    // Solo las cuentas activas, ordenadas por apodo
    public List<Users> findByEnabledTrueOrderByApodo();

    // Buscar por apodo (sin importar mayúsculas)
    public List<Users> findByApodoContainingIgnoreCaseOrderByApodo(String apodo);

    // Beneficiarias activas ordenadas alfabéticamente por apodo
    @Query(value = "SELECT DISTINCT u.* FROM users u " +
            "JOIN roles r ON r.user_id = u.id " +
            "WHERE u.enabled = true AND r.rol = 'USUARIA' " +
            "ORDER BY u.apodo", nativeQuery = true)
    public List<Users> findBeneficiariasActivas();


    // Beneficiarias activas ordenadas por fecha de ingreso (útil para turnos y rotaciones iniciales)
    @Query(value = "SELECT DISTINCT u.* FROM users u " +
            "JOIN roles r ON r.user_id = u.id " +
            "WHERE u.enabled = true AND r.rol = 'USUARIA' " +
            "ORDER BY u.fecha_ingreso ASC, u.apodo ASC", nativeQuery = true)
    public List<Users> findBeneficiariasActivasPorIngreso();

    // Beneficiarias activas que aún no completan su inducción
    public List<Users> findByEnabledTrueAndInduccionCompletaFalseOrderByFechaIngresoAsc();

    // Cuentas activas cuya fecha de egreso ya llegó o venció (para desactivación automática)
    public List<Users> findByEnabledTrueAndFechaEgresoLessThanEqual(LocalDate fecha);

    // RF-08 / HU-004: buscar usuarias por rol y estado (los dos filtros son opcionales)
    @Query(value = "SELECT DISTINCT u.* FROM users u " +
            "LEFT JOIN roles r ON r.user_id = u.id " +
            "WHERE (CAST(:rol AS varchar) IS NULL OR r.rol = :rol) " +
            "AND (CAST(:enabled AS boolean) IS NULL OR u.enabled = :enabled) " +
            "ORDER BY u.apodo", nativeQuery = true)
    public List<Users> buscarPorRolYEstado(@Param("rol") String rol, @Param("enabled") Boolean enabled);

    // RF-153 / HU-106: próximas salidas y cuántos turnos pendientes tienen después de su egreso
    @Query(value = "SELECT u.id, u.apodo, u.fecha_egreso, " +
            "  (SELECT COUNT(t.id_turno) FROM turno t WHERE t.id_usuario = u.id AND t.estado = 'PENDIENTE' " +
            "   AND t.fecha_programada >= u.fecha_egreso) " +
            "FROM users u WHERE u.enabled = true AND u.fecha_egreso BETWEEN CURRENT_DATE AND :hasta " +
            "ORDER BY u.fecha_egreso", nativeQuery = true)
    public List<Object[]> proximosEgresos(@Param("hasta") LocalDate hasta);

    // RF-142 / HU-097: ingresos y egresos de beneficiarias en un período
    @Query(value = "SELECT u.apodo, 'INGRESO', u.fecha_ingreso FROM users u WHERE u.fecha_ingreso BETWEEN :inicio AND :fin " +
            "UNION ALL " +
            "SELECT u.apodo, 'EGRESO', u.fecha_egreso FROM users u WHERE u.fecha_egreso BETWEEN :inicio AND :fin " +
            "ORDER BY 3", nativeQuery = true)
    public List<Object[]> ingresosYEgresos(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    // Username y correo únicos sin importar mayúsculas (al editar se excluye a la misma usuaria)
    public boolean existsByUsernameIgnoreCaseAndIdNot(String username, Long id);

    public boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    // RN-31: beneficiarias habilitadas para una actividad en una fecha (cuenta activa, participación activa y sin egreso)
    @Query(value = "SELECT COUNT(DISTINCT u.id) FROM users u " +
            "JOIN participacion_actividad p ON p.id_usuario = u.id " +
            "WHERE u.enabled = true AND p.activa = true AND UPPER(p.tipo_actividad) = UPPER(:actividad) " +
            "AND (u.fecha_egreso IS NULL OR u.fecha_egreso > :fecha)", nativeQuery = true)
    public int contarHabilitadas(@Param("actividad") String actividad, @Param("fecha") LocalDate fecha);
}
