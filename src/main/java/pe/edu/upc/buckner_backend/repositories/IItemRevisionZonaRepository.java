package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.ItemRevisionZona;

import java.util.List;

@Repository
public interface IItemRevisionZonaRepository extends JpaRepository<ItemRevisionZona, Long> {
    public List<ItemRevisionZona> findByZona_IdZonaAndActivoTrue(Long idZona);
    public List<ItemRevisionZona> findByZona_IdZona(Long idZona);
}