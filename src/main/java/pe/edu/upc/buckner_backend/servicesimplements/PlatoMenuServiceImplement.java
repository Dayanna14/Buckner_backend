package pe.edu.upc.buckner_backend.servicesimplements;


import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.PlatoMenu;
import pe.edu.upc.buckner_backend.repositories.IPlatoMenuRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPlatoMenuService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class PlatoMenuServiceImplement implements IPlatoMenuService {

    private final IPlatoMenuRepository pmR;

    public PlatoMenuServiceImplement(IPlatoMenuRepository pmR) {
        this.pmR = pmR;
    }

    @Override
    public void insert(PlatoMenu pm) {
        pmR.save(pm);
    }

    @Override
    public List<PlatoMenu> list() {
        return pmR.findAll();
    }

    @Override
    public void delete(Long id) {
        pmR.deleteById(id);
    }

    @Override
    public Optional<PlatoMenu> listId(Long id) {
        return pmR.findById(id);
    }

    @Override
    public void update(PlatoMenu pm) {
        pmR.save(pm);
    }

    @Override
    public List<PlatoMenu> listarPorMenu(Long idMenu) {
        return pmR.findByMenu_IdMenuSemanal(idMenu);
    }

    @Override
    public List<PlatoMenu> listarPorRangoFechas(LocalDate inicio, LocalDate fin) {
        return pmR.findByFechaBetween(inicio, fin);
    }

    @Override
    public boolean versionUsadaEnMenus(Long idVersion) {
        return pmR.existsByVersionReceta_IdVersion(idVersion);
    }

    @Override
    public List<Object[]> platosRepetidos(Long idMenu, int dias) {
        return pmR.platosRepetidos(idMenu, dias);
    }

    @Override
    public List<Object[]> porPersonaEntre(LocalDate desde, LocalDate hasta) {
        return pmR.porPersonaEntre(desde, hasta);
    }
}
