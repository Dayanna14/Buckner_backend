package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.HistorialGasto;

import java.util.List;
import java.util.Optional;

public interface IHistorialGastoService {
    public void insert(HistorialGasto historialGasto);
    public List<HistorialGasto> list();
    public void update(HistorialGasto historialGasto);
    public void delete(Long id);
    public Optional<HistorialGasto> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<HistorialGasto> listarPorGasto(Long idGasto);
}
