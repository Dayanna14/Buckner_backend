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
    @Query("SELECT DISTINCT r FROM RestriccionAlimentaria r, ProductoRestriccion pr, IngredientePlato ip, PlatoMenu pm " +
            "WHERE pr.restriccion = r AND ip.producto = pr.producto AND ip.versionReceta = pm.versionReceta " +
            "AND r.activa = true AND r.user.enabled = true " +
            "AND NOT EXISTS (SELECT a FROM AtencionRestriccion a WHERE a.platoMenu = pm AND a.restriccion = r) " +
            "AND pm.idPlatoMenu = :idPlatoMenu")
    public List<RestriccionAlimentaria> listarPendientesPorPlatoMenu(@Param("idPlatoMenu") Long idPlatoMenu);

    // Lo mismo, para todos los platos de un menú semanal
    @Query("SELECT COUNT(DISTINCT CONCAT(pm.idPlatoMenu, '-', r.idRestriccion)) FROM RestriccionAlimentaria r, ProductoRestriccion pr, IngredientePlato ip, PlatoMenu pm " +
            "WHERE pr.restriccion = r AND ip.producto = pr.producto AND ip.versionReceta = pm.versionReceta " +
            "AND r.activa = true AND r.user.enabled = true " +
            "AND NOT EXISTS (SELECT a FROM AtencionRestriccion a WHERE a.platoMenu = pm AND a.restriccion = r) " +
            "AND pm.menu.idMenuSemanal = :idMenu")
    public long contarPendientesPorMenu(@Param("idMenu") Long idMenu);
}
