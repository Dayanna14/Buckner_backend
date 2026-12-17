package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.InventarioMensual;
import pe.edu.upc.buckner_backend.repositories.IInventarioMensualRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IInventarioMensualService;

import java.util.List;
import java.util.Optional;

@Service
public class InventarioMensualServiceImplement implements IInventarioMensualService {

    private final IInventarioMensualRepository rR;

    public InventarioMensualServiceImplement(IInventarioMensualRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(InventarioMensual inventarioMensual) {
        rR.save(inventarioMensual);
    }

    @Override
    public List<InventarioMensual> list() {
        return rR.findAll();
    }

    @Override
    public void update(InventarioMensual inventarioMensual) {
        rR.save(inventarioMensual);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<InventarioMensual> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<InventarioMensual> listarPorMes(String mes) {
        return rR.findByMes(mes);
    }
}
