package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.CompatibilidadZona;

import java.util.List;

@Repository
public interface ICompatibilidadZonaRepository extends JpaRepository<CompatibilidadZona, Long> {
    public List<CompatibilidadZona> findByZonaOrigen_IdZona(Long idZona);

    // RN-39 / CA-HU022-05: dos zonas marcadas como no permitidas no se agrupan (en cualquier sentido)
    @Query(value = "SELECT COUNT(c.id_compatibilidad) > 0 FROM compatibilidad_zona c WHERE c.permitida = false " +
            "AND ((c.id_zona_origen = :idA AND c.id_zona_destino = :idB) OR (c.id_zona_origen = :idB AND c.id_zona_destino = :idA))", nativeQuery = true)
    public boolean sonIncompatibles(@Param("idA") Long idA, @Param("idB") Long idB);
}
