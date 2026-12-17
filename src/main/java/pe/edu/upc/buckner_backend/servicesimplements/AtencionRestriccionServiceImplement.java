package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.AtencionRestriccion;
import pe.edu.upc.buckner_backend.repositories.IAtencionRestriccionRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAtencionRestriccionService;

import java.util.List;
import java.util.Optional;

@Service
public class AtencionRestriccionServiceImplement implements IAtencionRestriccionService {

    private final IAtencionRestriccionRepository rR;

    public AtencionRestriccionServiceImplement(IAtencionRestriccionRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(AtencionRestriccion atencionRestriccion) {
        rR.save(atencionRestriccion);
    }

    @Override
    public List<AtencionRestriccion> list() {
        return rR.findAll();
    }

    @Override
    public void update(AtencionRestriccion atencionRestriccion) {
        rR.save(atencionRestriccion);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<AtencionRestriccion> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<AtencionRestriccion> listarPorPlatoMenu(Long idPlatoMenu) {
        return rR.findByPlatoMenu_IdPlatoMenu(idPlatoMenu);
    }

    @Override
    public boolean existe(Long idPlatoMenu, Long idRestriccion) {
        return rR.existsByPlatoMenu_IdPlatoMenuAndRestriccion_IdRestriccion(idPlatoMenu, idRestriccion);
    }
}
