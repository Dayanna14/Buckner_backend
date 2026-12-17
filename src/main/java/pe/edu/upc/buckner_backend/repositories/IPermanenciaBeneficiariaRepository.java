package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.PermanenciaBeneficiaria;

import java.util.List;

@Repository
public interface IPermanenciaBeneficiariaRepository extends JpaRepository<PermanenciaBeneficiaria, Long> {
    public List<PermanenciaBeneficiaria> findByUsuario_IdOrderByFechaIngresoDesc(Long idUsuario);
}
