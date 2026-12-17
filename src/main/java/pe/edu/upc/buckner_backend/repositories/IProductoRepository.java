package pe.edu.upc.buckner_backend.repositories;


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
}
