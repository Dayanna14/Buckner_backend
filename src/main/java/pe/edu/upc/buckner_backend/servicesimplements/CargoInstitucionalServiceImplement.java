package pe.edu.upc.buckner_backend.servicesimplements;

import java.time.LocalDate;
import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.CargoInstitucional;
import pe.edu.upc.buckner_backend.repositories.ICargoInstitucionalRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.ICargoInstitucionalService;

import java.util.List;
import java.util.Optional;

@Service
public class CargoInstitucionalServiceImplement implements ICargoInstitucionalService {

    private final ICargoInstitucionalRepository ciR;

    public CargoInstitucionalServiceImplement(ICargoInstitucionalRepository ciR) {
        this.ciR = ciR;
    }

    @Override
    public void insert(CargoInstitucional cargoInstitucional) {
        ciR.save(cargoInstitucional);
    }

    @Override
    public List<CargoInstitucional> list() {
        return ciR.findAll();
    }

    @Override
    public void update(CargoInstitucional cargoInstitucional) {
        ciR.save(cargoInstitucional);
    }

    @Override
    public void delete(Long id) {
        ciR.deleteById(id);
    }

    @Override
    public Optional<CargoInstitucional> listId(Long id) {
        return ciR.findById(id);
    }

    @Override
    public List<CargoInstitucional> listarPorUsuario(Long idUsuario) {
        return ciR.findByUsuario_Id(idUsuario);
    }

    @Override
    public boolean existeCruce(Long idUsuario, String nombreCargo, LocalDate inicio, LocalDate fin, Long idExcluido) {
        return ciR.existeCruce(idUsuario, nombreCargo, inicio, fin, idExcluido == null ? -1L : idExcluido);
    }
}
