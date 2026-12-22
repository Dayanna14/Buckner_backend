package pe.edu.upc.buckner_backend.servicesinterfaces;

import java.math.BigDecimal;
import pe.edu.upc.buckner_backend.entities.Gasto;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IGastoService {
    public void insert(Gasto gasto);
    public List<Gasto> list();
    public void update(Gasto gasto);
    public void delete(Long id);
    public Optional<Gasto> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<Gasto> listarPorCategoria(Long idCategoria);
    public List<Gasto> listarPorRango(LocalDate inicio, LocalDate fin);

    public List<Object[]> gastosPorCategoria(LocalDate inicio, LocalDate fin);

    public List<Object[]> gastosPorMes(LocalDate inicio, LocalDate fin);

    public boolean existenSinConfirmar(LocalDate inicio, LocalDate fin);
    public boolean existenSinSustento(LocalDate inicio, LocalDate fin);
    public BigDecimal sumarPorRango(LocalDate inicio, LocalDate fin);
}
