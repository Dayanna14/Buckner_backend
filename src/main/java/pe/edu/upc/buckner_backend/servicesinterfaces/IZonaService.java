package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.Zona;

import java.util.List;
import java.util.Optional;

public interface IZonaService {
    // CRUD
    public void insert(Zona zona);
    public List<Zona> list();
    public void delete(Long id);
    public Optional<Zona> listId(Long id);
    public void update(Zona zona);

    // Métodos personalizados
    public List<Zona> listarActivas();
    public List<Zona> obtenerPorFrecuencia(String frecuencia);
    public boolean existeNombre(String nombre);
}
