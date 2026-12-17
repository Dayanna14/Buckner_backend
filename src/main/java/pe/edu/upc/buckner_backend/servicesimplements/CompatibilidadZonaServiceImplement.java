package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.CompatibilidadZona;
import pe.edu.upc.buckner_backend.repositories.ICompatibilidadZonaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.ICompatibilidadZonaService;

import java.util.List;
import java.util.Optional;

@Service
public class CompatibilidadZonaServiceImplement implements ICompatibilidadZonaService {

    private final ICompatibilidadZonaRepository rR;

    public CompatibilidadZonaServiceImplement(ICompatibilidadZonaRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(CompatibilidadZona compatibilidadZona) {
        rR.save(compatibilidadZona);
    }

    @Override
    public List<CompatibilidadZona> list() {
        return rR.findAll();
    }

    @Override
    public void update(CompatibilidadZona compatibilidadZona) {
        rR.save(compatibilidadZona);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<CompatibilidadZona> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<CompatibilidadZona> listarPorZona(Long idZona) {
        return rR.findByZonaOrigen_IdZona(idZona);
    }
}
