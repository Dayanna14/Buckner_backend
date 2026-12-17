package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Zona;

import java.util.List;

@Repository
public interface IZonaRepository extends JpaRepository<Zona, Long> {
    public List<Zona> findByActivaTrueOrderByNombreAsc();
    public List<Zona> findByFrecuenciaIgnoreCase(String frecuencia);
    public boolean existsByNombreIgnoreCase(String nombre);
}