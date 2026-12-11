package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Plato;

import java.util.List;

@Repository
public interface IPlatoRepository  extends JpaRepository<Plato, Integer> {
    // Platos de un tipo para que la app arme el menú
    List<Plato> findByTipoProteinaAndActivoTrue(String tipoProteina);
}