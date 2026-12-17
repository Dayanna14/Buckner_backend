package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.ProductoRestriccion;

import java.util.List;

@Repository
public interface IProductoRestriccionRepository extends JpaRepository<ProductoRestriccion, Long> {
    public List<ProductoRestriccion> findByRestriccion_IdRestriccion(Long idRestriccion);
}
