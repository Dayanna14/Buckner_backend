package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.IngredientePlato;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IIngredientePlatoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IIngredientePlatoService;

import java.util.List;

@Service
public class IngredientePlatoServiceImplement implements IIngredientePlatoService {
    private final IIngredientePlatoRepository repo;

    public IngredientePlatoServiceImplement(IIngredientePlatoRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<IngredientePlato> list() {
        return repo.findAll();
    }

    @Override
    public IngredientePlato listId(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("IngredientePlato no encontrado: " + id));
    }

    @Override
    public IngredientePlato insert(IngredientePlato ingredientePlato) {
        return repo.save(ingredientePlato);
    }

    @Override
    public IngredientePlato update(IngredientePlato ingredientePlato) {
        listId(ingredientePlato.getIdIngrediente());
        return repo.save(ingredientePlato);
    }

    @Override
    public void delete(int id) {
        listId(id);
        repo.deleteById(id);
    }

    @Override
    public List<IngredientePlato> recetaDePlato(int idPlato) {
        return repo.findByPlatoIdPlato(idPlato);
    }
}
