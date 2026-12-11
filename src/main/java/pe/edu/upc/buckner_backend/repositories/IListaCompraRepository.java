package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.ListaCompra;

import java.util.List;

@Repository
public interface IListaCompraRepository  extends JpaRepository<ListaCompra, Integer> {
    // Listas de un tipo (MAKRO o SEMANAL), la más reciente primero
    List<ListaCompra> findByTipoOrderByFechaDesc(String tipo);
}