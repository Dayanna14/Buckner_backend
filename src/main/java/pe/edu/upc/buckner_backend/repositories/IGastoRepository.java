package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.Gasto;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IGastoRepository extends JpaRepository<Gasto, Long> {
    public List<Gasto> findByCategoria_IdCategoria(Long idCategoria);
    public List<Gasto> findByFechaBetweenOrderByFechaAsc(LocalDate inicio, LocalDate fin);
}
