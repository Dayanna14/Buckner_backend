package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.RestriccionAlimentaria;

import java.util.List;

@Repository
public interface IRestriccionAlimentariaRepository extends JpaRepository<RestriccionAlimentaria, Long> {

    public List<RestriccionAlimentaria> findByUser_IdAndActivaTrue(Long idUsuario);

    public List<RestriccionAlimentaria> findByActivaTrueAndUser_EnabledTrue();

    // Restricciones activas de usuarias habilitadas que chocan con algún ingrediente del plato del menú
    // y que todavía no tienen una atención (alternativa) registrada
    @Query(value = "SELECT DISTINCT r.* " +
            "FROM restriccion_alimentaria r " +
            "JOIN users u ON u.id = r.id_usuario " +
            "JOIN producto_restriccion pr ON pr.id_restriccion = r.id_restriccion " +
            "JOIN ingrediente_plato ip ON ip.id_producto = pr.id_producto " +
            "JOIN plato_menu pm ON pm.id_version = ip.id_version " +
            "WHERE r.activa = true AND u.enabled = true " +
            "AND NOT EXISTS (SELECT 1 FROM atencion_restriccion a WHERE a.id_plato_menu = pm.id_plato_menu AND a.id_restriccion = r.id_restriccion) " +
            "AND pm.id_plato_menu = :idPlatoMenu", nativeQuery = true)
    public List<RestriccionAlimentaria> listarPendientesPorPlatoMenu(@Param("idPlatoMenu") Long idPlatoMenu);

    // Lo mismo, para todos los platos de un menú semanal
    @Query(value = "SELECT COUNT(DISTINCT CONCAT(pm.id_plato_menu, '-', r.id_restriccion)) " +
            "FROM restriccion_alimentaria r " +
            "JOIN users u ON u.id = r.id_usuario " +
            "JOIN producto_restriccion pr ON pr.id_restriccion = r.id_restriccion " +
            "JOIN ingrediente_plato ip ON ip.id_producto = pr.id_producto " +
            "JOIN plato_menu pm ON pm.id_version = ip.id_version " +
            "WHERE r.activa = true AND u.enabled = true " +
            "AND NOT EXISTS (SELECT 1 FROM atencion_restriccion a WHERE a.id_plato_menu = pm.id_plato_menu AND a.id_restriccion = r.id_restriccion) " +
            "AND pm.id_menu = :idMenu", nativeQuery = true)
    public long contarPendientesPorMenu(@Param("idMenu") Long idMenu);

    // Restricciones activas de usuarias habilitadas que chocan con los ingredientes de una versión de receta
    // (la usa el generador de menús para preferir platos sin conflictos, RN-56)
    @Query(value = "SELECT DISTINCT r.* " +
            "FROM restriccion_alimentaria r " +
            "JOIN users u ON u.id = r.id_usuario " +
            "JOIN producto_restriccion pr ON pr.id_restriccion = r.id_restriccion " +
            "JOIN ingrediente_plato ip ON ip.id_producto = pr.id_producto " +
            "WHERE r.activa = true AND u.enabled = true " +
            "AND ip.id_version = :idVersion", nativeQuery = true)
    public List<RestriccionAlimentaria> listarConflictosPorVersion(@Param("idVersion") Long idVersion);

    // RN-56 / HU-036: restricciones de un menú que todavía no tienen alternativa registrada
    @Query(value = "SELECT DISTINCT pm.id_plato_menu, pm.fecha, p.nombre, u.apodo, r.descripcion " +
            "FROM restriccion_alimentaria r " +
            "JOIN users u ON u.id = r.id_usuario " +
            "JOIN producto_restriccion pr ON pr.id_restriccion = r.id_restriccion " +
            "JOIN ingrediente_plato ip ON ip.id_producto = pr.id_producto " +
            "JOIN plato_menu pm ON pm.id_version = ip.id_version " +
            "JOIN version_receta vr ON vr.id_version = pm.id_version " +
            "JOIN plato p ON p.id_plato = vr.id_plato " +
            "WHERE r.activa = true AND u.enabled = true " +
            "AND NOT EXISTS (SELECT 1 FROM atencion_restriccion a WHERE a.id_plato_menu = pm.id_plato_menu AND a.id_restriccion = r.id_restriccion) " +
            "AND pm.id_menu = :idMenu " +
            "ORDER BY pm.fecha, u.apodo", nativeQuery = true)
    public List<Object[]> restriccionesPendientesPorMenu(@Param("idMenu") Long idMenu);

    // ¿Esa restricción choca con el plato del menú y aún no tiene atención registrada?
    @Query(value = "SELECT COUNT(r.id_restriccion) > 0 " +
            "FROM restriccion_alimentaria r " +
            "JOIN users u ON u.id = r.id_usuario " +
            "JOIN producto_restriccion pr ON pr.id_restriccion = r.id_restriccion " +
            "JOIN ingrediente_plato ip ON ip.id_producto = pr.id_producto " +
            "JOIN plato_menu pm ON pm.id_version = ip.id_version " +
            "WHERE r.activa = true AND u.enabled = true " +
            "AND NOT EXISTS (SELECT 1 FROM atencion_restriccion a WHERE a.id_plato_menu = pm.id_plato_menu AND a.id_restriccion = r.id_restriccion) " +
            "AND pm.id_plato_menu = :idPlatoMenu AND r.id_restriccion = :idRestriccion", nativeQuery = true)
    public boolean existePendiente(@Param("idPlatoMenu") Long idPlatoMenu, @Param("idRestriccion") Long idRestriccion);
}
