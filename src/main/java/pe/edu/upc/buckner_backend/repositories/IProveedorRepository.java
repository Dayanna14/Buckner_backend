package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Proveedor;

import java.util.Optional;

@Repository
public interface IProveedorRepository extends JpaRepository<Proveedor, Long> {
    public Optional<Proveedor> findByRuc(String ruc);
}
