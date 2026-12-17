package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.ItemRevisionZona;
import pe.edu.upc.buckner_backend.repositories.IItemRevisionZonaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IItemRevisionZonaService;


import java.util.List;
import java.util.Optional;

@Service
public class ItemRevisionZonaServiceImplement implements IItemRevisionZonaService {
    private final IItemRevisionZonaRepository iR;

    public ItemRevisionZonaServiceImplement(IItemRevisionZonaRepository iR) {
        this.iR = iR;
    }

    @Override
    public void insert(ItemRevisionZona item) {
        iR.save(item);
    }

    @Override
    public List<ItemRevisionZona> list() {
        return iR.findAll();
    }

    @Override
    public void delete(Long id) {
        iR.deleteById(id);
    }

    @Override
    public Optional<ItemRevisionZona> listId(Long id) {
        return iR.findById(id);
    }

    @Override
    public void update(ItemRevisionZona item) {
        iR.save(item);
    }

    @Override
    public List<ItemRevisionZona> listarActivosPorZona(Long idZona) {
        return iR.findByZona_IdZonaAndActivoTrue(idZona);
    }

    @Override
    public List<ItemRevisionZona> listarPorZona(Long idZona) {
        return iR.findByZona_IdZona(idZona);
    }
}