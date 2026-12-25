package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.CategoriaGasto;

import java.util.List;

@Repository
public interface ICategoriaGastoRepository extends JpaRepository<CategoriaGasto, Long> {
    public List<CategoriaGasto> findByActivaTrueOrderByOrdenAscNombreAsc();
    public boolean existsByNombreIgnoreCase(String nombre);
}
