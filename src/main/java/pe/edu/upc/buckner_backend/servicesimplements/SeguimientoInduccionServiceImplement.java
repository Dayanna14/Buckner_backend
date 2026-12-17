package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.SeguimientoInduccion;
import pe.edu.upc.buckner_backend.repositories.ISeguimientoInduccionRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.ISeguimientoInduccionService;

import java.util.List;
import java.util.Optional;

@Service
public class SeguimientoInduccionServiceImplement implements ISeguimientoInduccionService {

    private final ISeguimientoInduccionRepository rR;

    public SeguimientoInduccionServiceImplement(ISeguimientoInduccionRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(SeguimientoInduccion seguimientoInduccion) {
        rR.save(seguimientoInduccion);
    }

    @Override
    public List<SeguimientoInduccion> list() {
        return rR.findAll();
    }

    @Override
    public void update(SeguimientoInduccion seguimientoInduccion) {
        rR.save(seguimientoInduccion);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<SeguimientoInduccion> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<SeguimientoInduccion> listarPorUsuario(Long idUsuario) {
        return rR.findByUsuario_IdOrderByFechaAsc(idUsuario);
    }
}
