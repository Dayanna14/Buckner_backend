package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.PropuestaDelegacion;
import pe.edu.upc.buckner_backend.repositories.IPropuestaDelegacionRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPropuestaDelegacionService;

import java.util.List;
import java.util.Optional;

@Service
public class PropuestaDelegacionServiceImplement implements IPropuestaDelegacionService {

    private final IPropuestaDelegacionRepository pdR;

    public PropuestaDelegacionServiceImplement(IPropuestaDelegacionRepository pdR) {
        this.pdR = pdR;
    }

    @Override
    public void insert(PropuestaDelegacion propuesta) {
        pdR.save(propuesta);
    }

    @Override
    public List<PropuestaDelegacion> list() {
        return pdR.findAll();
    }

    @Override
    public void update(PropuestaDelegacion propuesta) {
        pdR.save(propuesta);
    }

    @Override
    public void delete(Long id) {
        pdR.deleteById(id);
    }

    @Override
    public Optional<PropuestaDelegacion> listId(Long id) {
        return pdR.findById(id);
    }

    @Override
    public List<PropuestaDelegacion> listarPorEstado(String estado) {
        return pdR.findByEstadoIgnoreCaseOrderByFechaPropuestaDesc(estado);
    }

    @Override
    public boolean existeEstado(String estado) {
        return pdR.existsByEstadoIgnoreCase(estado);
    }

    @Override
    public List<Object[]> listarElegibles() {
        return pdR.listarElegibles();
    }
}
