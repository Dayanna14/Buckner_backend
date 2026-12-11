package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Aviso;

import java.util.List;

@Repository
public interface IAvisoRepository extends JpaRepository<Aviso, Integer> {
    List<Aviso> findAllByOrderByFechaDesc();

    // Avisos que una chica todavía no ha visto
    @Query("SELECT a FROM Aviso a WHERE NOT EXISTS " +
            "(SELECT l FROM AvisoLectura l WHERE l.aviso = a AND l.usuario.id = :idUsuario) ORDER BY a.fecha DESC")
    List<Aviso> noLeidos(@Param("idUsuario") Long idUsuario);
}