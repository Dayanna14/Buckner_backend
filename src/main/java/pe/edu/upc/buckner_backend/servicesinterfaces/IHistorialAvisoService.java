package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.HistorialAviso;

import java.util.List;
import java.util.Optional;

public interface IHistorialAvisoService {
    public void insert(HistorialAviso historialAviso);
    public List<HistorialAviso> list();
    public void update(HistorialAviso historialAviso);
    public void delete(Long id);
    public Optional<HistorialAviso> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<HistorialAviso> listarPorAviso(Long idAviso);
}
