package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.IngredientePlato;

import java.util.List;

@Repository
public interface IIngredientePlatoRepository  extends JpaRepository<IngredientePlato, Long> {
    // Receta de un plato
    // Receta vigente de un plato
    public List<IngredientePlato> findByVersionReceta_Plato_IdPlatoAndVersionReceta_Estado(Long idPlato, String estado);
    public List<IngredientePlato> findByVersionReceta_IdVersion(Long idVersion);
    public boolean existsByVersionReceta_IdVersionAndProducto_IdProducto(Long idVersion, Long idProducto);
    public boolean existsByVersionReceta_IdVersionAndProducto_IdProductoAndIdIngredienteNot(Long idVersion, Long idProducto, Long idIngrediente);
}
