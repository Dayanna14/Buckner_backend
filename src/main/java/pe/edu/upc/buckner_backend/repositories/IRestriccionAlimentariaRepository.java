package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.RestriccionAlimentaria;

import java.util.List;

@Repository
public interface IRestriccionAlimentariaRepository extends JpaRepository<RestriccionAlimentaria, Long> {

    public List<RestriccionAlimentaria> findByUser_IdAndActivaTrue(Long idUsuario);

    public List<RestriccionAlimentaria> findByActivaTrueAndUser_EnabledTrue();
}