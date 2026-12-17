package pe.edu.upc.buckner_backend.servicesinterfaces;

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
}