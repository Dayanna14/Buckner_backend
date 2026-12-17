package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.AprobacionMenu;

import java.util.List;

@Repository
public interface IAprobacionMenuRepository extends JpaRepository<AprobacionMenu, Long> {
    public List<AprobacionMenu> findByMenuSemanal_IdMenuSemanal(Long idMenuSemanal);
}
