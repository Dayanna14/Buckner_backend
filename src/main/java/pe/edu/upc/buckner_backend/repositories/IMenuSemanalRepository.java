package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.MenuSemanal;

import java.util.List;

@Repository
public interface IMenuSemanalRepository extends JpaRepository<MenuSemanal, Long> {
    public List<MenuSemanal> findByEstadoIgnoreCase(String estado);
}
