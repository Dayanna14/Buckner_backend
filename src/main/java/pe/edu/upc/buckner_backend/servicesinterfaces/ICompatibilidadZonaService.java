package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.CompatibilidadZona;

import java.util.List;
import java.util.Optional;

public interface ICompatibilidadZonaService {
    public void insert(CompatibilidadZona compatibilidadZona);
    public List<CompatibilidadZona> list();
    public void update(CompatibilidadZona compatibilidadZona);
    public void delete(Long id);
    public Optional<CompatibilidadZona> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<CompatibilidadZona> listarPorZona(Long idZona);

    public boolean sonIncompatibles(Long idA, Long idB);
}
