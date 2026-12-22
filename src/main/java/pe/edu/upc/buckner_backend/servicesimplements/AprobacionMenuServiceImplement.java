package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.AprobacionMenu;
import pe.edu.upc.buckner_backend.repositories.IAprobacionMenuRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAprobacionMenuService;

import java.util.List;
import java.util.Optional;

@Service
public class AprobacionMenuServiceImplement implements IAprobacionMenuService {

    private final IAprobacionMenuRepository amR;

    public AprobacionMenuServiceImplement(IAprobacionMenuRepository amR) {
        this.amR = amR;
    }

    @Override
    public void insert(AprobacionMenu aprobacionMenu) {
        amR.save(aprobacionMenu);
    }

    @Override
    public List<AprobacionMenu> list() {
        return amR.findAll();
    }

    @Override
    public void update(AprobacionMenu aprobacionMenu) {
        amR.save(aprobacionMenu);
    }

    @Override
    public void delete(Long id) {
        amR.deleteById(id);
    }

    @Override
    public Optional<AprobacionMenu> listId(Long id) {
        return amR.findById(id);
    }

    @Override
    public List<AprobacionMenu> listarPorMenu(Long idMenuSemanal) {
        return amR.findByMenuSemanal_IdMenuSemanal(idMenuSemanal);
    }
}
