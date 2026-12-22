package pe.edu.upc.buckner_backend.servicesimplements;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Aviso;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IAvisoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAvisoService;

import java.util.List;
import java.util.Optional;

@Service
public class AvisoServiceImplement implements IAvisoService {
    private final IAvisoRepository aR;

    public AvisoServiceImplement(IAvisoRepository aR) {
        this.aR = aR;
    }

    @Override
    public void insert(Aviso aviso) {
        aR.save(aviso);
    }

    @Override
    public List<Aviso> list() {
        return aR.findAll();
    }

    @Override
    public void delete(Long id) {
        aR.deleteById(id);
    }

    @Override
    public Optional<Aviso> listId(Long id) {
        return aR.findById(id);
    }

    @Override
    public void update(Aviso aviso) {
        aR.save(aviso);
    }

    @Override
    public List<Aviso> listarActivos() {
        return aR.findByActivoTrue();
    }

    @Override
    public List<Aviso> listarPorTipo(String tipo) {
        return aR.findByTipoIgnoreCase(tipo);
    }

    @Override
    public List<Aviso> buscar(LocalDate inicio, LocalDate fin, Long idAutora, boolean incluirRetirados) {
        return aR.buscar(inicio, fin, idAutora, incluirRetirados);
    }
}
