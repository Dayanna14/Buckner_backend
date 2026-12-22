package pe.edu.upc.buckner_backend.servicesimplements;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Gasto;
import pe.edu.upc.buckner_backend.repositories.IGastoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IGastoService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class GastoServiceImplement implements IGastoService {

    private final IGastoRepository gR;

    public GastoServiceImplement(IGastoRepository gR) {
        this.gR = gR;
    }

    @Override
    public void insert(Gasto gasto) {
        gR.save(gasto);
    }

    @Override
    public List<Gasto> list() {
        return gR.findAll();
    }

    @Override
    public void update(Gasto gasto) {
        gR.save(gasto);
    }

    @Override
    public void delete(Long id) {
        gR.deleteById(id);
    }

    @Override
    public Optional<Gasto> listId(Long id) {
        return gR.findById(id);
    }

    @Override
    public List<Gasto> listarPorCategoria(Long idCategoria) {
        return gR.findByCategoria_IdCategoria(idCategoria);
    }

    @Override
    public List<Gasto> listarPorRango(LocalDate inicio, LocalDate fin) {
        return gR.findByFechaBetweenOrderByFechaAsc(inicio, fin);
    }

    @Override
    public List<Object[]> gastosPorCategoria(LocalDate inicio, LocalDate fin) {
        return gR.gastosPorCategoria(inicio, fin);
    }

    @Override
    public List<Object[]> gastosPorMes(LocalDate inicio, LocalDate fin) {
        return gR.gastosPorMes(inicio, fin);
    }

    @Override
    public boolean existenSinConfirmar(LocalDate inicio, LocalDate fin) {
        return gR.existenSinConfirmar(inicio, fin);
    }

    @Override
    public boolean existenSinSustento(LocalDate inicio, LocalDate fin) {
        return gR.existenSinSustento(inicio, fin);
    }

    @Override
    public BigDecimal sumarPorRango(LocalDate inicio, LocalDate fin) {
        return gR.sumarPorRango(inicio, fin);
    }
}
