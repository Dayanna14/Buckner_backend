package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.IngredientePlato;
import pe.edu.upc.buckner_backend.repositories.IIngredientePlatoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IIngredientePlatoService;

import java.util.List;
import java.util.Optional;

@Service
public class IngredientePlatoServiceImplement implements IIngredientePlatoService {

    private final IIngredientePlatoRepository ipR;

    public IngredientePlatoServiceImplement(IIngredientePlatoRepository ipR) {
        this.ipR = ipR;
    }

    @Override
    public void insert(IngredientePlato ip) {
        ipR.save(ip);
    }

    @Override
    public List<IngredientePlato> list() {
        return ipR.findAll();
    }

    @Override
    public void delete(Long id) {
        ipR.deleteById(id);
    }

    @Override
    public Optional<IngredientePlato> listId(Long id) {
        return ipR.findById(id);
    }

    @Override
    public void update(IngredientePlato ip) {
        ipR.save(ip);
    }

    @Override
    public List<IngredientePlato> listarPorPlato(Long idPlato) {
        return ipR.findByVersionReceta_Plato_IdPlatoAndVersionReceta_Estado(idPlato, "VIGENTE");
    }

    @Override
    public List<IngredientePlato> listarPorVersion(Long idVersion) {
        return ipR.findByVersionReceta_IdVersion(idVersion);
    }

    @Override
    public boolean existeProductoEnVersion(Long idVersion, Long idProducto, Long idIngredienteExcluido) {
        return idIngredienteExcluido == null
                ? ipR.existsByVersionReceta_IdVersionAndProducto_IdProducto(idVersion, idProducto)
                : ipR.existsByVersionReceta_IdVersionAndProducto_IdProductoAndIdIngredienteNot(idVersion, idProducto, idIngredienteExcluido);
    }
}
