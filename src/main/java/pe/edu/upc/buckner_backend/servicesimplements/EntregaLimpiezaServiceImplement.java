package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.EntregaLimpieza;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IEntregaLimpiezaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IEntregaLimpiezaService;

import java.util.List;
import java.util.Optional;

@Service
public class EntregaLimpiezaServiceImplement implements IEntregaLimpiezaService {
    private final IEntregaLimpiezaRepository eR;

    public EntregaLimpiezaServiceImplement(IEntregaLimpiezaRepository eR) {
        this.eR = eR;
    }

    @Override
    public void insert(EntregaLimpieza entrega) {
        eR.save(entrega);
    }

    @Override
    public List<EntregaLimpieza> list() {
        return eR.findAll();
    }

    @Override
    public void delete(Long id) {
        eR.deleteById(id);
    }

    @Override
    public Optional<EntregaLimpieza> listId(Long id) {
        return eR.findById(id);
    }

    @Override
    public void update(EntregaLimpieza entrega) {
        eR.save(entrega);
    }

    @Override
    public List<EntregaLimpieza> listarPorTurno(Long idTurno) {
        return eR.findByTurno_IdTurnoOrderByFechaEntregaDesc(idTurno);
    }

    @Override
    public List<EntregaLimpieza> listarPorEstadoRevision(String estadoRevision) {
        return eR.findByEstadoRevisionIgnoreCaseOrderByFechaEntregaAsc(estadoRevision);
    }

    @Override
    public List<EntregaLimpieza> listarPorUsuario(Long idUsuario) {
        return eR.findByTurno_User_IdOrderByFechaEntregaDesc(idUsuario);
    }

    @Override
    public List<Object[]> contarEntregasPorZona() {
        return eR.contarEntregasPorZona();
    }
}
