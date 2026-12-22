package pe.edu.upc.buckner_backend.servicesinterfaces;

import java.time.LocalDate;
import java.math.BigDecimal;
import pe.edu.upc.buckner_backend.entities.EntregaDinero;

import java.util.List;
import java.util.Optional;

public interface IEntregaDineroService {
    public void insert(EntregaDinero entregaDinero);
    public List<EntregaDinero> list();
    public void update(EntregaDinero entregaDinero);
    public void delete(Long id);
    public Optional<EntregaDinero> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<EntregaDinero> listarPorLista(Long idLista);

    public BigDecimal sumarPorLista(Long idLista);

    public boolean existeDuplicada(Long idLista, Long idRecibidoPor, BigDecimal monto, LocalDate dia);
}
