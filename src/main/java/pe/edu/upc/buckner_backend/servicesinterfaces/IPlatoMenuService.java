package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.PlatoMenu;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IPlatoMenuService {
    // CRUD
    public void insert(PlatoMenu pm);
    public List<PlatoMenu> list();
    public void delete(Long id);
    public Optional<PlatoMenu> listId(Long id);
    public void update(PlatoMenu pm);
    public List<PlatoMenu> listarPorMenu(Long idMenu);
    public List<PlatoMenu> listarPorRangoFechas(LocalDate inicio, LocalDate fin);
    public boolean versionUsadaEnMenus(Long idVersion);

    public List<Object[]> platosRepetidos(Long idMenu, int dias);

    public List<Object[]> porPersonaEntre(LocalDate desde, LocalDate hasta);
}
