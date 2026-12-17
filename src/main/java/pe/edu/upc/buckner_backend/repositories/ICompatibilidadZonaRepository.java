package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.CompatibilidadZona;

import java.util.List;

@Repository
public interface ICompatibilidadZonaRepository extends JpaRepository<CompatibilidadZona, Long> {
    public List<CompatibilidadZona> findByZonaOrigen_IdZona(Long idZona);
}
