package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.EntregaLimpieza;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IEntregaLimpiezaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IEntregaLimpiezaService;

import java.util.List;

@Service
public class EntregaLimpiezaServiceImplement implements IEntregaLimpiezaService {
    private final IEntregaLimpiezaRepository repo;

    public EntregaLimpiezaServiceImplement(IEntregaLimpiezaRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<EntregaLimpieza> list() {
        return repo.findAll();
    }

    @Override
    public EntregaLimpieza listId(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EntregaLimpieza no encontrado: " + id));
    }

    @Override
    public EntregaLimpieza insert(EntregaLimpieza entregaLimpieza) {
        return repo.save(entregaLimpieza);
    }

    @Override
    public EntregaLimpieza update(EntregaLimpieza entregaLimpieza) {
        listId(entregaLimpieza.getIdEntrega());
        return repo.save(entregaLimpieza);
    }

    @Override
    public void delete(int id) {
        listId(id);
        repo.deleteById(id);
    }

    @Override
    public List<EntregaLimpieza> porRevisar(Long idReceptora) {
        return repo.findByReceptoraIdAndEstado(idReceptora, "PENDIENTE");
    }

    @Override
    public List<EntregaLimpieza> historialDeTurno(int idTurno) {
        return repo.findByTurnoIdTurnoOrderByIntento(idTurno);
    }

    @Override
    public List< Object[]> desacuerdos() {
        return repo.desacuerdos();
    }
}
