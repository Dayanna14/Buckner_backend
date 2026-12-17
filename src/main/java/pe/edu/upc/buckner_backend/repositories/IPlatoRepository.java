package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Plato;

import java.util.List;

@Repository
public interface IPlatoRepository  extends JpaRepository<Plato, Long> {
    public List<Plato> findByTipoProteinaIgnoreCase(String tipoProteina);
    public List<Plato> findByActivoTrue();
    public boolean existsByNombreIgnoreCase(String nombre);
    public boolean existsByNombreIgnoreCaseAndIdPlatoNot(String nombre, Long id);
}
