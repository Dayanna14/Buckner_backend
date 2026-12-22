package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.InventarioDetalle;

import java.util.List;

@Repository
public interface IInventarioDetalleRepository extends JpaRepository<InventarioDetalle, Long> {
    public List<InventarioDetalle> findByInventario_IdInventario(Long idInventario);

    // Un producto aparece una sola vez en cada inventario mensual
    public boolean existsByInventario_IdInventarioAndProducto_IdProductoAndIdDetalleNot(Long idInventario, Long idProducto, Long idDetalle);
}
