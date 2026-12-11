package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.AvisoLectura;

@Repository
public interface IAvisoLecturaRepository extends JpaRepository<AvisoLectura, Integer> {
    // Cuántas vieron un aviso (para admin: "visto por 5 de 7")
    long countByAvisoIdAviso(int idAviso);

    // Para no marcar dos veces
    boolean existsByAvisoIdAvisoAndUsuarioId(int idAviso, Long idUsuario);
}