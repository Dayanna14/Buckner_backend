package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.PropuestaDelegacion;
import pe.edu.upc.buckner_backend.repositories.IPropuestaDelegacionRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPropuestaDelegacionService;

import java.util.List;
import java.util.Optional;

@Service
public class PropuestaDelegacionServiceImplement implements IPropuestaDelegacionService {

    private final IPropuestaDelegacionRepository rR;

    public PropuestaDelegacionServiceImplement(IPropuestaDelegacionRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(PropuestaDelegacion propuestaDelegacion) {
        rR.save(propuestaDelegacion);
    }

    @Override
    public List<PropuestaDelegacion> list() {
        return rR.findAll();
    }

    @Override
    public void update(PropuestaDelegacion propuestaDelegacion) {
        rR.save(propuestaDelegacion);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<PropuestaDelegacion> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<PropuestaDelegacion> listarPorEstado(String estado) {
        return rR.findByEstadoIgnoreCase(estado);
    }
}
