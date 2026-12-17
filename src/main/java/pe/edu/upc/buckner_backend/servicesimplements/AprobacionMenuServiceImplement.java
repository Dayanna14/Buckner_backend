package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.AprobacionMenu;
import pe.edu.upc.buckner_backend.repositories.IAprobacionMenuRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAprobacionMenuService;

import java.util.List;
import java.util.Optional;

@Service
public class AprobacionMenuServiceImplement implements IAprobacionMenuService {

    private final IAprobacionMenuRepository rR;

    public AprobacionMenuServiceImplement(IAprobacionMenuRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(AprobacionMenu aprobacionMenu) {
        rR.save(aprobacionMenu);
    }

    @Override
    public List<AprobacionMenu> list() {
        return rR.findAll();
    }

    @Override
    public void update(AprobacionMenu aprobacionMenu) {
        rR.save(aprobacionMenu);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<AprobacionMenu> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<AprobacionMenu> listarPorMenu(Long idMenuSemanal) {
        return rR.findByMenuSemanal_IdMenuSemanal(idMenuSemanal);
    }
}
