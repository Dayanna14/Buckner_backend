package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.PlatoMenu;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IPlatoMenuRepository extends JpaRepository<PlatoMenu, Long> {
    public List<PlatoMenu> findByMenu_IdMenuSemanal(Long idMenu);
    public List<PlatoMenu> findByFechaBetween(LocalDate inicio, LocalDate fin);
    public boolean existsByVersionReceta_IdVersion(Long idVersion);

    // RN-55 / HU-034: platos del menú que ya se prepararon en los :dias días anteriores a la semana
    @Query(value = "SELECT pm.fecha, p.nombre, MAX(prev.fecha) " +
            "FROM plato_menu pm " +
            "JOIN menu_semanal ms ON ms.id_menu_semanal = pm.id_menu " +
            "JOIN version_receta vr ON vr.id_version = pm.id_version " +
            "JOIN plato p ON p.id_plato = vr.id_plato " +
            "JOIN version_receta vr2 ON vr2.id_plato = vr.id_plato " +
            "JOIN plato_menu prev ON prev.id_version = vr2.id_version " +
            "WHERE pm.id_menu = :idMenu " +
            "AND prev.fecha < ms.fecha_inicio AND prev.fecha >= ms.fecha_inicio - :dias " +
            "GROUP BY pm.fecha, p.nombre " +
            "ORDER BY pm.fecha", nativeQuery = true)
    public List<Object[]> platosRepetidos(@Param("idMenu") Long idMenu, @Param("dias") int dias);

    // Lo que piden por persona los platos de esos días, por producto
    @Query(value = "SELECT ip.id_producto, SUM(ip.cantidad_por_persona) FROM plato_menu pm " +
            "JOIN menu_semanal ms ON ms.id_menu_semanal = pm.id_menu AND ms.estado IN ('APROBADO', 'PUBLICADO') " +
            "JOIN ingrediente_plato ip ON ip.id_version = pm.id_version " +
            "WHERE pm.fecha BETWEEN :desde AND :hasta GROUP BY ip.id_producto", nativeQuery = true)
    public List<Object[]> porPersonaEntre(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);
}
