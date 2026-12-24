package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.ClavePush;

import java.util.Optional;

@Repository
public interface IClavePushRepository extends JpaRepository<ClavePush, Long> {
    public Optional<ClavePush> findFirstByOrderByIdClaveAsc();
}
