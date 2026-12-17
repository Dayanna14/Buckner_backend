package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.RendicionCompra;

import java.util.List;

@Repository
public interface IRendicionCompraRepository extends JpaRepository<RendicionCompra, Long> {
    public List<RendicionCompra> findByEstadoIgnoreCase(String estado);

    // Para impedir dos rendiciones de la misma lista de compra
    public boolean existsByLista_IdLista(Long idLista);
}
