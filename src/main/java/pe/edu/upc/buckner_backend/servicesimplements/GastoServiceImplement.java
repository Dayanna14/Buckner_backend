package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Gasto;
import pe.edu.upc.buckner_backend.repositories.IGastoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IGastoService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class GastoServiceImplement implements IGastoService {

    private final IGastoRepository rR;

    public GastoServiceImplement(IGastoRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(Gasto gasto) {
        rR.save(gasto);
    }

    @Override
    public List<Gasto> list() {
        return rR.findAll();
    }

    @Override
    public void update(Gasto gasto) {
        rR.save(gasto);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<Gasto> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<Gasto> listarPorCategoria(Long idCategoria) {
        return rR.findByCategoria_IdCategoria(idCategoria);
    }

    @Override
    public List<Gasto> listarPorRango(LocalDate inicio, LocalDate fin) {
        return rR.findByFechaBetweenOrderByFechaAsc(inicio, fin);
    }
}
