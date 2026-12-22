package pe.edu.upc.buckner_backend.repositories;

import java.time.LocalDate;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.EntregaDinero;

import java.util.List;

@Repository
public interface IEntregaDineroRepository extends JpaRepository<EntregaDinero, Long> {
    public List<EntregaDinero> findByLista_IdLista(Long idLista);

    // Suma del dinero entregado para una lista (para cuadrar la rendición)
    @Query(value = "SELECT COALESCE(SUM(e.monto), 0) FROM entrega_dinero e WHERE e.id_lista = :idLista", nativeQuery = true)
    public BigDecimal sumarPorLista(@Param("idLista") Long idLista);

    // Misma lista, misma receptora, mismo monto y mismo día = entrega duplicada
    @Query(value = "SELECT COUNT(e.id_entrega_dinero) > 0 FROM entrega_dinero e " +
            "WHERE e.id_lista = :idLista AND e.id_recibido_por = :idRecibidoPor " +
            "AND e.monto = :monto AND CAST(e.fecha AS date) = :dia", nativeQuery = true)
    public boolean existeDuplicada(@Param("idLista") Long idLista, @Param("idRecibidoPor") Long idRecibidoPor,
                                   @Param("monto") BigDecimal monto, @Param("dia") LocalDate dia);
}
