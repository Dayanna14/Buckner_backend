package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.ItemRevisionZona;

import java.util.List;

@Repository
public interface IItemRevisionZonaRepository extends JpaRepository<ItemRevisionZona, Integer> {
    // Checklist de una zona
    List<ItemRevisionZona> findByZonaIdZonaOrderByOrden(int idZona);
}