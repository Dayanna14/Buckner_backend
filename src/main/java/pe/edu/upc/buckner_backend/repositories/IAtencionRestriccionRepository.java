package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.AtencionRestriccion;

import java.util.List;

@Repository
public interface IAtencionRestriccionRepository extends JpaRepository<AtencionRestriccion, Long> {
    public List<AtencionRestriccion> findByPlatoMenu_IdPlatoMenu(Long idPlatoMenu);
    public boolean existsByPlatoMenu_IdPlatoMenuAndRestriccion_IdRestriccion(Long idPlatoMenu, Long idRestriccion);
}
