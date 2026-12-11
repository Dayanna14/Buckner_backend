package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.ItemRevisionZona;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IItemRevisionZonaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IItemRevisionZonaService;

import java.util.List;

@Service
public class ItemRevisionZonaServiceImplement implements IItemRevisionZonaService {
    private final IItemRevisionZonaRepository repo;

    public ItemRevisionZonaServiceImplement(IItemRevisionZonaRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<ItemRevisionZona> list() {
        return repo.findAll();
    }

    @Override
    public ItemRevisionZona listId(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ItemRevisionZona no encontrado: " + id));
    }

    @Override
    public ItemRevisionZona insert(ItemRevisionZona itemRevisionZona) {
        return repo.save(itemRevisionZona);
    }

    @Override
    public ItemRevisionZona update(ItemRevisionZona itemRevisionZona) {
        listId(itemRevisionZona.getIdItem());
        return repo.save(itemRevisionZona);
    }

    @Override
    public void delete(int id) {
        listId(id);
        repo.deleteById(id);
    }

    @Override
    public List<ItemRevisionZona> listarPorZona(int idZona) {
        return repo.findByZonaIdZonaOrderByOrden(idZona);
    }
}