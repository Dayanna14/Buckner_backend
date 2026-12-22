package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.ItemRevisionZona;
import pe.edu.upc.buckner_backend.repositories.IItemRevisionZonaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IItemRevisionZonaService;


import java.util.List;
import java.util.Optional;

@Service
public class ItemRevisionZonaServiceImplement implements IItemRevisionZonaService {
    private final IItemRevisionZonaRepository irzR;

    public ItemRevisionZonaServiceImplement(IItemRevisionZonaRepository irzR) {
        this.irzR = irzR;
    }

    @Override
    public void insert(ItemRevisionZona item) {
        irzR.save(item);
    }

    @Override
    public List<ItemRevisionZona> list() {
        return irzR.findAll();
    }

    @Override
    public void delete(Long id) {
        irzR.deleteById(id);
    }

    @Override
    public Optional<ItemRevisionZona> listId(Long id) {
        return irzR.findById(id);
    }

    @Override
    public void update(ItemRevisionZona item) {
        irzR.save(item);
    }

    @Override
    public List<ItemRevisionZona> listarActivosPorZona(Long idZona) {
        return irzR.findByZona_IdZonaAndActivoTrue(idZona);
    }

    @Override
    public List<ItemRevisionZona> listarPorZona(Long idZona) {
        return irzR.findByZona_IdZona(idZona);
    }
}