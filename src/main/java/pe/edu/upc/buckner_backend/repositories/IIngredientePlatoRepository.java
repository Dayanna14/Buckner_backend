package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.IngredientePlato;

import java.util.List;

@Repository
public interface IIngredientePlatoRepository  extends JpaRepository<IngredientePlato, Integer> {
    // Receta de un plato
    List<IngredientePlato> findByPlatoIdPlato(int idPlato);
}