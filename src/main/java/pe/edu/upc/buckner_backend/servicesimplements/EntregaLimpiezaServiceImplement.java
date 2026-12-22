package pe.edu.upc.buckner_backend.servicesimplements;

import java.time.LocalDateTime;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.EntregaLimpieza;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IEntregaLimpiezaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IEntregaLimpiezaService;

import java.util.List;
import java.util.Optional;

@Service
public class EntregaLimpiezaServiceImplement implements IEntregaLimpiezaService {
    private final IEntregaLimpiezaRepository elR;

    public EntregaLimpiezaServiceImplement(IEntregaLimpiezaRepository elR) {
        this.elR = elR;
    }

    @Override
    public void insert(EntregaLimpieza entrega) {
        elR.save(entrega);
    }

    @Override
    public List<EntregaLimpieza> list() {
        return elR.findAll();
    }

    @Override
    public void delete(Long id) {
        elR.deleteById(id);
    }

    @Override
    public Optional<EntregaLimpieza> listId(Long id) {
        return elR.findById(id);
    }

    @Override
    public void update(EntregaLimpieza entrega) {
        elR.save(entrega);
    }

    @Override
    public List<EntregaLimpieza> listarPorTurno(Long idTurno) {
        return elR.findByTurno_IdTurnoOrderByFechaEntregaDesc(idTurno);
    }

    @Override
    public List<EntregaLimpieza> listarPorEstadoRevision(String estadoRevision) {
        return elR.findByEstadoRevisionIgnoreCaseOrderByFechaEntregaAsc(estadoRevision);
    }

    @Override
    public List<EntregaLimpieza> listarPorUsuario(Long idUsuario) {
        return elR.findByTurno_User_IdOrderByFechaEntregaDesc(idUsuario);
    }

    @Override
    public List<Object[]> contarEntregasPorZona() {
        return elR.contarEntregasPorZona();
    }

    @Override
    public List<Object[]> listarAtrasadas() {
        return elR.listarAtrasadas();
    }

    @Override
    public List<Object[]> contarRechazosPorTurno() {
        return elR.contarRechazosPorTurno();
    }

    @Override
    public List<Object[]> contarRechazosPorArea() {
        return elR.contarRechazosPorArea();
    }

    @Override
    public List<EntregaLimpieza> listarCorreccionesPorVencer(LocalDateTime desde, LocalDateTime hasta) {
        return elR.findByEstadoRevisionIgnoreCaseAndFechaLimiteCorreccionBetween("RECHAZADA", desde, hasta);
    }

    @Override
    public List<EntregaLimpieza> listarCorreccionesVencidas(LocalDateTime fecha) {
        return elR.findByEstadoRevisionIgnoreCaseAndFechaLimiteCorreccionBefore("RECHAZADA", fecha);
    }
}
