package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.NombreProducto;

import java.util.Optional;

@Repository
public interface INombreProductoRepository extends JpaRepository<NombreProducto, Long> {
    public Optional<NombreProducto> findByClave(String clave);
}
