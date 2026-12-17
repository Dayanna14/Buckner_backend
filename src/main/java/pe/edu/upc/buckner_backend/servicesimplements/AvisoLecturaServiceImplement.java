package pe.edu.upc.buckner_backend.servicesimplements;


import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.AvisoLectura;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IAvisoLecturaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAvisoLecturaService;

import java.util.List;
import java.util.Optional;

@Service
public class AvisoLecturaServiceImplement implements IAvisoLecturaService {
    private final IAvisoLecturaRepository alR;

    public AvisoLecturaServiceImplement(IAvisoLecturaRepository alR) {
        this.alR = alR;
    }

    @Override
    public void insert(AvisoLectura al) {
        alR.save(al);
    }

    @Override
    public List<AvisoLectura> list() {
        return alR.findAll();
    }

    @Override
    public void delete(Long id) {
        alR.deleteById(id);
    }

    @Override
    public Optional<AvisoLectura> listId(Long id) {
        return alR.findById(id);
    }

    @Override
    public void update(AvisoLectura al) {
        alR.save(al);
    }

    @Override
    public List<AvisoLectura> listarPorAviso(Long idAviso) {
        return alR.findByAviso_IdAviso(idAviso);
    }

    @Override
    public List<AvisoLectura> listarPorUsuario(Long idUsuario) {
        return alR.findByUsuario_Id(idUsuario);
    }
}
