package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.IngredientePlato;

import java.util.List;

@Repository
public interface IIngredientePlatoRepository  extends JpaRepository<IngredientePlato, Long> {
    // Receta de un plato
    public List<IngredientePlato> findByPlato_IdPlato(Long idPlato);
}