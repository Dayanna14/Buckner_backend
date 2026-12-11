package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Zona;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IZonaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IZonaService;

import java.util.List;

@Service
public class ZonaServiceImplement implements IZonaService {
    private final IZonaRepository repo;

    public ZonaServiceImplement(IZonaRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Zona> list() {
        return repo.findAll();
    }

    @Override
    public Zona listId(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Zona no encontrado: " + id));
    }

    @Override
    public Zona insert(Zona zona) {
        return repo.save(zona);
    }

    @Override
    public Zona update(Zona zona) {
        listId(zona.getIdZona());
        return repo.save(zona);
    }

    @Override
    public void delete(int id) {
        listId(id);
        repo.deleteById(id);
    }

    @Override
    public List<Zona> listarActivas() {
        return repo.findByActivaTrueOrderByOrden();
    }
}