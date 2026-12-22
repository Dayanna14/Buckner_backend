package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.InventarioMensual;
import pe.edu.upc.buckner_backend.repositories.IInventarioMensualRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IInventarioMensualService;

import java.util.List;
import java.util.Optional;

@Service
public class InventarioMensualServiceImplement implements IInventarioMensualService {

    private final IInventarioMensualRepository imR;

    public InventarioMensualServiceImplement(IInventarioMensualRepository imR) {
        this.imR = imR;
    }

    @Override
    public void insert(InventarioMensual inventarioMensual) {
        imR.save(inventarioMensual);
    }

    @Override
    public List<InventarioMensual> list() {
        return imR.findAll();
    }

    @Override
    public void update(InventarioMensual inventarioMensual) {
        imR.save(inventarioMensual);
    }

    @Override
    public void delete(Long id) {
        imR.deleteById(id);
    }

    @Override
    public Optional<InventarioMensual> listId(Long id) {
        return imR.findById(id);
    }

    @Override
    public List<InventarioMensual> listarPorMes(String mes) {
        return imR.findByMes(mes);
    }
}
