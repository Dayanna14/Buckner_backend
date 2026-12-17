package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Aviso;

import java.util.List;

@Repository
public interface IAvisoRepository extends JpaRepository<Aviso, Long> {
    public List<Aviso> findByActivoTrue();
    public List<Aviso> findByTipoIgnoreCase(String tipo);
}