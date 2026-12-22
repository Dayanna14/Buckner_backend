package pe.edu.upc.buckner_backend.servicesimplements;

import java.time.LocalDate;
import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.MenuSemanal;
import pe.edu.upc.buckner_backend.repositories.IMenuSemanalRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IMenuSemanalService;

import java.util.List;
import java.util.Optional;

@Service
public class MenuSemanalServiceImplement implements IMenuSemanalService {

    private final IMenuSemanalRepository msR;

    public MenuSemanalServiceImplement(IMenuSemanalRepository msR) {
        this.msR = msR;
    }

    @Override
    public void insert(MenuSemanal menuSemanal) {
        msR.save(menuSemanal);
    }

    @Override
    public List<MenuSemanal> list() {
        return msR.findAll();
    }

    @Override
    public void update(MenuSemanal menuSemanal) {
        msR.save(menuSemanal);
    }

    @Override
    public void delete(Long id) {
        msR.deleteById(id);
    }

    @Override
    public Optional<MenuSemanal> listId(Long id) {
        return msR.findById(id);
    }

    @Override
    public List<MenuSemanal> listarPorEstado(String estado) {
        return msR.findByEstadoIgnoreCase(estado);
    }

    @Override
    public boolean existeCruce(LocalDate inicio, LocalDate fin, Long idExcluido) {
        return msR.existsByFechaInicioLessThanEqualAndFechaFinGreaterThanEqualAndIdMenuSemanalNot(fin, inicio, idExcluido == null ? -1L : idExcluido);
    }

    @Override
    public List<MenuSemanal> buscar(String mes, String plato) {
        return msR.buscar(mes, plato);
    }
}
