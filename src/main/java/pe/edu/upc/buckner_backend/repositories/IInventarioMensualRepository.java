package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.InventarioMensual;

import java.util.List;

@Repository
public interface IInventarioMensualRepository extends JpaRepository<InventarioMensual, Long> {
    public List<InventarioMensual> findByMes(String mes);
}
