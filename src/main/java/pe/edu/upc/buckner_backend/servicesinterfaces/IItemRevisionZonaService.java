package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.ItemRevisionZona;

import java.util.List;
import java.util.Optional;

public interface IItemRevisionZonaService {
    // CRUD
    public void insert(ItemRevisionZona item);
    public List<ItemRevisionZona> list();
    public void delete(Long id);
    public Optional<ItemRevisionZona> listId(Long id);
    public void update(ItemRevisionZona item);

    // Métodos personalizados
    public List<ItemRevisionZona> listarActivosPorZona(Long idZona);
    public List<ItemRevisionZona> listarPorZona(Long idZona);
}
