package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.CargoInstitucional;

import java.util.List;

@Repository
public interface ICargoInstitucionalRepository extends JpaRepository<CargoInstitucional, Long> {
    public List<CargoInstitucional> findByUsuario_Id(Long idUsuario);
}
