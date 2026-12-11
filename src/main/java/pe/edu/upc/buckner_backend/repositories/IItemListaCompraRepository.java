package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.ItemListaCompra;

import java.util.List;

@Repository
public interface IItemListaCompraRepository extends JpaRepository<ItemListaCompra, Integer> {
    List<ItemListaCompra> findByListaIdLista(int idLista);
}
