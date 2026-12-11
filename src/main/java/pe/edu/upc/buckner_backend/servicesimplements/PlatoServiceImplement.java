package pe.edu.upc.buckner_backend.servicesimplements;


import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Plato;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IPlatoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPlatoService;

import java.util.List;

@Service
public class PlatoServiceImplement implements IPlatoService {
    private final IPlatoRepository repo;

    public PlatoServiceImplement(IPlatoRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Plato> list() {
        return repo.findAll();
    }

    @Override
    public Plato listId(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plato no encontrado: " + id));
    }

    @Override
    public Plato insert(Plato plato) {
        return repo.save(plato);
    }

    @Override
    public Plato update(Plato plato) {
        listId(plato.getIdPlato());
        return repo.save(plato);
    }

    @Override
    public void delete(int id) {
        listId(id);
        repo.deleteById(id);
    }

    @Override
    public List<Plato> listarPorProteina(String tipoProteina) {
        return repo.findByTipoProteinaAndActivoTrue(tipoProteina);
    }
}
