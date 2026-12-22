package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.AtencionRestriccion;
import pe.edu.upc.buckner_backend.repositories.IAtencionRestriccionRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAtencionRestriccionService;

import java.util.List;
import java.util.Optional;

@Service
public class AtencionRestriccionServiceImplement implements IAtencionRestriccionService {

    private final IAtencionRestriccionRepository arR;

    public AtencionRestriccionServiceImplement(IAtencionRestriccionRepository arR) {
        this.arR = arR;
    }

    @Override
    public void insert(AtencionRestriccion atencionRestriccion) {
        arR.save(atencionRestriccion);
    }

    @Override
    public List<AtencionRestriccion> list() {
        return arR.findAll();
    }

    @Override
    public void update(AtencionRestriccion atencionRestriccion) {
        arR.save(atencionRestriccion);
    }

    @Override
    public void delete(Long id) {
        arR.deleteById(id);
    }

    @Override
    public Optional<AtencionRestriccion> listId(Long id) {
        return arR.findById(id);
    }

    @Override
    public List<AtencionRestriccion> listarPorPlatoMenu(Long idPlatoMenu) {
        return arR.findByPlatoMenu_IdPlatoMenu(idPlatoMenu);
    }

    @Override
    public boolean existe(Long idPlatoMenu, Long idRestriccion) {
        return arR.existsByPlatoMenu_IdPlatoMenuAndRestriccion_IdRestriccion(idPlatoMenu, idRestriccion);
    }
}
