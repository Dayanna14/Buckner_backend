package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.MenuMensual;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface IMenuMensualRepository  extends JpaRepository<MenuMensual, Integer> {
    // El menú de un mes (mes = primer día, ej. 2027-01-01)
    Optional<MenuMensual> findByMes(LocalDate mes);
}