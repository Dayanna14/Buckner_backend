package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.DevolucionDinero;
import pe.edu.upc.buckner_backend.repositories.IDevolucionDineroRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IDevolucionDineroService;

import java.util.List;
import java.util.Optional;

@Service
public class DevolucionDineroServiceImplement implements IDevolucionDineroService {

    private final IDevolucionDineroRepository rR;

    public DevolucionDineroServiceImplement(IDevolucionDineroRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(DevolucionDinero devolucionDinero) {
        rR.save(devolucionDinero);
    }

    @Override
    public List<DevolucionDinero> list() {
        return rR.findAll();
    }

    @Override
    public void update(DevolucionDinero devolucionDinero) {
        rR.save(devolucionDinero);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<DevolucionDinero> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<DevolucionDinero> listarPorRendicion(Long idRendicion) {
        return rR.findByRendicion_IdRendicion(idRendicion);
    }
}
