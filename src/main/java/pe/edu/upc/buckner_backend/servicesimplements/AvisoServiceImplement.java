package pe.edu.upc.buckner_backend.servicesimplements;


import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Aviso;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IAvisoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAvisoService;

import java.util.List;

@Service
public class AvisoServiceImplement implements IAvisoService {
    private final IAvisoRepository repo;

    public AvisoServiceImplement(IAvisoRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Aviso> list() {
        return repo.findAll();
    }

    @Override
    public Aviso listId(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aviso no encontrado: " + id));
    }

    @Override
    public Aviso insert(Aviso aviso) {
        return repo.save(aviso);
    }

    @Override
    public Aviso update(Aviso aviso) {
        listId(aviso.getIdAviso());
        return repo.save(aviso);
    }

    @Override
    public void delete(int id) {
        listId(id);
        repo.deleteById(id);
    }

    @Override
    public List<Aviso> listarRecientes() {
        return repo.findAllByOrderByFechaDesc();
    }

    @Override
    public List<Aviso> noLeidos(Long idUsuario) {
        return repo.noLeidos(idUsuario);
    }
}
