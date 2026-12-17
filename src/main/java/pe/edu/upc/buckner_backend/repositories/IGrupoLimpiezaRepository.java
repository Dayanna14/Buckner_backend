package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.GrupoLimpieza;

import java.util.List;

@Repository
public interface IGrupoLimpiezaRepository extends JpaRepository<GrupoLimpieza, Long> {
    public List<GrupoLimpieza> findByFechaFinIsNullOrderByNombreAsc();
}
