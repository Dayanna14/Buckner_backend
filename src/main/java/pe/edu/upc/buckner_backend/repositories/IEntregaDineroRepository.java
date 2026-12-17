package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.EntregaDinero;

import java.util.List;

@Repository
public interface IEntregaDineroRepository extends JpaRepository<EntregaDinero, Long> {
    public List<EntregaDinero> findByLista_IdLista(Long idLista);
}
