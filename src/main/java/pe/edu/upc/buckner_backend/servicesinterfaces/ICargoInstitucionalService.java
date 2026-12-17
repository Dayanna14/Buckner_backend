package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.CargoInstitucional;

import java.util.List;
import java.util.Optional;

public interface ICargoInstitucionalService {
    public void insert(CargoInstitucional cargoInstitucional);
    public List<CargoInstitucional> list();
    public void update(CargoInstitucional cargoInstitucional);
    public void delete(Long id);
    public Optional<CargoInstitucional> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<CargoInstitucional> listarPorUsuario(Long idUsuario);
}
