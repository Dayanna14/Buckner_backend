package pe.edu.upc.buckner_backend.servicesimplements;


import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.MenuMensual;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IMenuMensualRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IMenuMensualService;

import java.time.LocalDate;
import java.util.List;

@Service
public class MenuMensualServiceImplement implements IMenuMensualService {
    private final IMenuMensualRepository repo;

    public MenuMensualServiceImplement(IMenuMensualRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<MenuMensual> list() {
        return repo.findAll();
    }

    @Override
    public MenuMensual listId(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MenuMensual no encontrado: " + id));
    }

    @Override
    public MenuMensual insert(MenuMensual menuMensual) {
        return repo.save(menuMensual);
    }

    @Override
    public MenuMensual update(MenuMensual menuMensual) {
        listId(menuMensual.getIdMenu());
        return repo.save(menuMensual);
    }

    @Override
    public void delete(int id) {
        listId(id);
        repo.deleteById(id);
    }

    @Override
    public MenuMensual buscarPorMes(LocalDate mes) {
        return repo.findByMes(mes)
                .orElseThrow(() -> new ResourceNotFoundException("No hay menú para el mes " + mes));
    }
}

