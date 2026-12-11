package pe.edu.upc.buckner_backend.servicesimplements;


import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.PlatoMenu;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IPlatoMenuRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPlatoMenuService;

import java.time.LocalDate;
import java.util.List;

@Service
public class PlatoMenuServiceImplement implements IPlatoMenuService {
    private final IPlatoMenuRepository repo;

    public PlatoMenuServiceImplement(IPlatoMenuRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<PlatoMenu> list() {
        return repo.findAll();
    }

    @Override
    public PlatoMenu listId(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PlatoMenu no encontrado: " + id));
    }

    @Override
    public PlatoMenu insert(PlatoMenu platoMenu) {
        return repo.save(platoMenu);
    }

    @Override
    public PlatoMenu update(PlatoMenu platoMenu) {
        listId(platoMenu.getIdPlatoMenu());
        return repo.save(platoMenu);
    }

    @Override
    public void delete(int id) {
        listId(id);
        repo.deleteById(id);
    }

    @Override
    public List<PlatoMenu> listarPorMenu(int idMenu) {
        return repo.findByMenuIdMenuOrderByFecha(idMenu);
    }

    @Override
    public List<PlatoMenu> listarPorFecha(LocalDate fecha) {
        return repo.findByFecha(fecha);
    }
}
