package pe.edu.upc.buckner_backend.servicesinterfaces;

import java.math.BigDecimal;
import pe.edu.upc.buckner_backend.entities.Comprobante;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IComprobanteService {
    // CRUD
    public void insert(Comprobante c);
    public List<Comprobante> list();
    public void delete(Long id);
    public Optional<Comprobante> listId(Long id);
    public void update(Comprobante c);
    public List<Comprobante> listarPorLista(Long idLista);

    public List<Object[]> gastoPorMesYTipo(LocalDate inicio, LocalDate fin);

    public boolean existeSerieNumero(String serie, String numero, Long idExcluido);
    public BigDecimal sumarPorLista(Long idLista);
    public boolean existenSinConfirmar(Long idLista);
}
