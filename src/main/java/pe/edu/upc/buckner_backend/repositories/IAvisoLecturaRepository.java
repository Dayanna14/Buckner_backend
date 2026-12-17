package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.AvisoLectura;

import java.util.List;

@Repository
public interface IAvisoLecturaRepository extends JpaRepository<AvisoLectura, Long> {
    public List<AvisoLectura> findByAviso_IdAviso(Long idAviso);
    public List<AvisoLectura> findByUsuario_Id(Long idUsuario);
}