package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Comprobante;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IComprobanteRepository extends JpaRepository<Comprobante, Long> {
    public List<Comprobante> findByListaCompra_IdLista(Long idLista);
}