package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.CompatibilidadZona;
import pe.edu.upc.buckner_backend.repositories.ICompatibilidadZonaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.ICompatibilidadZonaService;

import java.util.List;
import java.util.Optional;

@Service
public class CompatibilidadZonaServiceImplement implements ICompatibilidadZonaService {

    private final ICompatibilidadZonaRepository czR;

    public CompatibilidadZonaServiceImplement(ICompatibilidadZonaRepository czR) {
        this.czR = czR;
    }

    @Override
    public void insert(CompatibilidadZona compatibilidadZona) {
        czR.save(compatibilidadZona);
    }

    @Override
    public List<CompatibilidadZona> list() {
        return czR.findAll();
    }

    @Override
    public void update(CompatibilidadZona compatibilidadZona) {
        czR.save(compatibilidadZona);
    }

    @Override
    public void delete(Long id) {
        czR.deleteById(id);
    }

    @Override
    public Optional<CompatibilidadZona> listId(Long id) {
        return czR.findById(id);
    }

    @Override
    public List<CompatibilidadZona> listarPorZona(Long idZona) {
        return czR.findByZonaOrigen_IdZona(idZona);
    }

    @Override
    public boolean sonIncompatibles(Long idA, Long idB) {
        return czR.sonIncompatibles(idA, idB);
    }
}
