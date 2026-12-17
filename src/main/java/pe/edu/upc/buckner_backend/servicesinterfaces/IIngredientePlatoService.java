package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.IngredientePlato;

import java.util.List;
import java.util.Optional;

public interface IIngredientePlatoService {
    // CRUD
    public void insert(IngredientePlato ip);
    public List<IngredientePlato> list();
    public void delete(Long id);
    public Optional<IngredientePlato> listId(Long id);
    public void update(IngredientePlato ip);
    public List<IngredientePlato> listarPorPlato(Long idPlato);
    public List<IngredientePlato> listarPorVersion(Long idVersion);
    public boolean existeProductoEnVersion(Long idVersion, Long idProducto, Long idIngredienteExcluido);
}
