package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.CargoInstitucional;
import pe.edu.upc.buckner_backend.repositories.ICargoInstitucionalRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.ICargoInstitucionalService;

import java.util.List;
import java.util.Optional;

@Service
public class CargoInstitucionalServiceImplement implements ICargoInstitucionalService {

    private final ICargoInstitucionalRepository rR;

    public CargoInstitucionalServiceImplement(ICargoInstitucionalRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(CargoInstitucional cargoInstitucional) {
        rR.save(cargoInstitucional);
    }

    @Override
    public List<CargoInstitucional> list() {
        return rR.findAll();
    }

    @Override
    public void update(CargoInstitucional cargoInstitucional) {
        rR.save(cargoInstitucional);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<CargoInstitucional> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<CargoInstitucional> listarPorUsuario(Long idUsuario) {
        return rR.findByUsuario_Id(idUsuario);
    }
}
