package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.SeguimientoInduccion;
import pe.edu.upc.buckner_backend.repositories.ISeguimientoInduccionRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.ISeguimientoInduccionService;

import java.util.List;
import java.util.Optional;

@Service
public class SeguimientoInduccionServiceImplement implements ISeguimientoInduccionService {

    private final ISeguimientoInduccionRepository siR;

    public SeguimientoInduccionServiceImplement(ISeguimientoInduccionRepository siR) {
        this.siR = siR;
    }

    @Override
    public void insert(SeguimientoInduccion seguimientoInduccion) {
        siR.save(seguimientoInduccion);
    }

    @Override
    public List<SeguimientoInduccion> list() {
        return siR.findAll();
    }

    @Override
    public void update(SeguimientoInduccion seguimientoInduccion) {
        siR.save(seguimientoInduccion);
    }

    @Override
    public void delete(Long id) {
        siR.deleteById(id);
    }

    @Override
    public Optional<SeguimientoInduccion> listId(Long id) {
        return siR.findById(id);
    }

    @Override
    public List<SeguimientoInduccion> listarPorUsuario(Long idUsuario) {
        return siR.findByUsuario_IdOrderByFechaAsc(idUsuario);
    }
}
