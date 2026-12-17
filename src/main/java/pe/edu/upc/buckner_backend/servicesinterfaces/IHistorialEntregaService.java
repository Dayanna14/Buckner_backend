package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.HistorialEntrega;

import java.util.List;
import java.util.Optional;

public interface IHistorialEntregaService {
    public void insert(HistorialEntrega historialEntrega);
    public List<HistorialEntrega> list();
    public void update(HistorialEntrega historialEntrega);
    public void delete(Long id);
    public Optional<HistorialEntrega> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<HistorialEntrega> listarPorEntrega(Long idEntrega);
}
