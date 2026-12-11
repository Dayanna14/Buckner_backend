package pe.edu.upc.buckner_backend.servicesimplements;


import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.AvisoLectura;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IAvisoLecturaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAvisoLecturaService;

import java.util.List;

@Service
public class AvisoLecturaServiceImplement implements IAvisoLecturaService {
    private final IAvisoLecturaRepository repo;

    public AvisoLecturaServiceImplement(IAvisoLecturaRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<AvisoLectura> list() {
        return repo.findAll();
    }

    @Override
    public AvisoLectura listId(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AvisoLectura no encontrado: " + id));
    }

    @Override
    public AvisoLectura insert(AvisoLectura avisoLectura) {
        return repo.save(avisoLectura);
    }

    @Override
    public AvisoLectura update(AvisoLectura avisoLectura) {
        listId(avisoLectura.getIdLectura());
        return repo.save(avisoLectura);
    }

    @Override
    public void delete(int id) {
        listId(id);
        repo.deleteById(id);
    }

    @Override
    public long contarLecturas(int idAviso) {
        return repo.countByAvisoIdAviso(idAviso);
    }

    @Override
    public boolean yaLeyo(int idAviso, Long idUsuario) {
        return repo.existsByAvisoIdAvisoAndUsuarioId(idAviso, idUsuario);
    }
}
