package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.InventarioMensual;

import java.util.List;
import java.util.Optional;

public interface IInventarioMensualService {
    public void insert(InventarioMensual inventarioMensual);
    public List<InventarioMensual> list();
    public void update(InventarioMensual inventarioMensual);
    public void delete(Long id);
    public Optional<InventarioMensual> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<InventarioMensual> listarPorMes(String mes);
}
