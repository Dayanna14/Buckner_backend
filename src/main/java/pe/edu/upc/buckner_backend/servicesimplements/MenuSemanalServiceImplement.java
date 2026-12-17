package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.MenuSemanal;
import pe.edu.upc.buckner_backend.repositories.IMenuSemanalRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IMenuSemanalService;

import java.util.List;
import java.util.Optional;

@Service
public class MenuSemanalServiceImplement implements IMenuSemanalService {

    private final IMenuSemanalRepository rR;

    public MenuSemanalServiceImplement(IMenuSemanalRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(MenuSemanal menuSemanal) {
        rR.save(menuSemanal);
    }

    @Override
    public List<MenuSemanal> list() {
        return rR.findAll();
    }

    @Override
    public void update(MenuSemanal menuSemanal) {
        rR.save(menuSemanal);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<MenuSemanal> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<MenuSemanal> listarPorEstado(String estado) {
        return rR.findByEstadoIgnoreCase(estado);
    }
}
