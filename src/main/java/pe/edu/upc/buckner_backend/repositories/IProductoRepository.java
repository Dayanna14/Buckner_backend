package pe.edu.upc.buckner_backend.repositories;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Producto;

import java.util.List;
import java.util.Optional;

@Repository
public interface IProductoRepository extends JpaRepository<Producto, Integer> {
    // Para el escáner de código de barras
    Optional<Producto> findByCodigoBarras(String codigoBarras);

    // Productos que se acaban en menos de 7 días
    @Query(value = "SELECT * FROM producto WHERE consumo_diario > 0 " +
            "AND stock_estimado / consumo_diario < 7 ORDER BY stock_estimado / consumo_diario", nativeQuery = true)
    List<Producto> porAcabarse();
}