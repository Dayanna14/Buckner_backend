package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.PlatoMenu;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IPlatoMenuRepository extends JpaRepository<PlatoMenu, Long> {
    public List<PlatoMenu> findByMenu_IdMenuSemanal(Long idMenu);
    public List<PlatoMenu> findByFechaBetween(LocalDate inicio, LocalDate fin);
    public boolean existsByVersionReceta_IdVersion(Long idVersion);
}
