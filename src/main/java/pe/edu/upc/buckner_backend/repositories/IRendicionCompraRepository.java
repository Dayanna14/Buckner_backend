package pe.edu.upc.buckner_backend.repositories;

import java.time.LocalDate;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.RendicionCompra;

import java.util.List;

@Repository
public interface IRendicionCompraRepository extends JpaRepository<RendicionCompra, Long> {
    public List<RendicionCompra> findByEstadoIgnoreCase(String estado);

    // Para impedir dos rendiciones de la misma lista de compra
    public boolean existsByLista_IdLista(Long idLista);

    // RF-152 / HU-105: rendiciones sin aprobar o con saldo sin devolver
    @Query(value = "SELECT r.id_rendicion, r.id_lista, u.apodo, r.total_recibido, r.total_gastado, r.saldo_calculado, " +
            "  COALESCE(r.monto_devuelto, 0), r.estado " +
            "FROM rendicion_compra r JOIN lista_compra l ON l.id_lista = r.id_lista JOIN users u ON u.id = l.id_usuario " +
            "WHERE r.estado <> 'APROBADA' OR r.saldo_calculado - COALESCE(r.monto_devuelto, 0) <> 0 " +
            "ORDER BY r.id_rendicion", nativeQuery = true)
    public List<Object[]> listarPendientesODiferencias();
}
