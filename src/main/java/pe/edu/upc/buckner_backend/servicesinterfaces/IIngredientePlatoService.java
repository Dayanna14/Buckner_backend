package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.IngredientePlato;

import java.util.List;

public interface IIngredientePlatoService {
    // CRUD
    List<IngredientePlato> list();
    IngredientePlato listId(int id);
    IngredientePlato insert(IngredientePlato ingredientePlato);
    IngredientePlato update(IngredientePlato ingredientePlato);
    void delete(int id);

    // Consultas propias
    List<IngredientePlato> recetaDePlato(int idPlato);
}