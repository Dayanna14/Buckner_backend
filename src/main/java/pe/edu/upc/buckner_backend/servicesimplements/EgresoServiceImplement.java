package pe.edu.upc.buckner_backend.servicesimplements;

import java.time.LocalDate;
import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Egreso;
import pe.edu.upc.buckner_backend.repositories.IEgresoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IEgresoService;

import java.util.List;
import java.util.Optional;

@Service
public class EgresoServiceImplement implements IEgresoService {

    private final IEgresoRepository eR;

    public EgresoServiceImplement(IEgresoRepository eR) {
        this.eR = eR;
    }

    @Override
    public void insert(Egreso egreso) {
        eR.save(egreso);
    }

    @Override
    public List<Egreso> list() {
        return eR.findAll();
    }

    @Override
    public void update(Egreso egreso) {
        eR.save(egreso);
    }

    @Override
    public void delete(Long id) {
        eR.deleteById(id);
    }

    @Override
    public Optional<Egreso> listId(Long id) {
        return eR.findById(id);
    }

    @Override
    public List<Egreso> listarPorEstado(String estado) {
        return eR.findByEstadoIgnoreCase(estado);
    }

    @Override
    public List<Egreso> listarPorEjecutar(LocalDate fecha) {
        return eR.findByEstadoIgnoreCaseAndFechaProgramadaLessThanEqual("CONFIRMADO", fecha);
    }

    @Override
    public List<Object[]> pendientesDeUsuaria(Long idUsuario, LocalDate desde) {
        return eR.pendientesDeUsuaria(idUsuario, desde);
    }
}
