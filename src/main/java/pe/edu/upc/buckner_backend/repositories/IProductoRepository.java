package pe.edu.upc.buckner_backend.repositories;

import java.time.LocalDate;
import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Producto;

import java.util.List;
import java.util.Optional;

@Repository
public interface IProductoRepository extends JpaRepository<Producto, Long> {
    public List<Producto> findByCategoriaIgnoreCase(String categoria);
    public boolean existsByNombreIgnoreCase(String nombre);
    public boolean existsByNombreIgnoreCaseAndIdProductoNot(String nombre, Long id);

    // RF-148: productos activos con stock estimado igual o menor al mínimo
    @Query(value = "SELECT p.id_producto, p.nombre, p.unidad, p.stock_estimado, p.stock_minimo FROM producto p " +
            "WHERE p.activo = true AND p.stock_minimo IS NOT NULL AND COALESCE(p.stock_estimado, 0) <= p.stock_minimo " +
            "ORDER BY p.nombre", nativeQuery = true)
    public List<Object[]> listarParaReposicion();
}
