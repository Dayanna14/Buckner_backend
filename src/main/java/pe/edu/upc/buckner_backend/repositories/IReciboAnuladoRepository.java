package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.ReciboAnulado;

@Repository
public interface IReciboAnuladoRepository extends JpaRepository<ReciboAnulado, Long> {
}
