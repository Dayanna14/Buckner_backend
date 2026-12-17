package pe.edu.upc.buckner_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.buckner_backend.entities.MenuMensual;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface IMenuMensualRepository  extends JpaRepository<MenuMensual, Long> {
    public List<MenuMensual> findByMesIgnoreCase(String mes);
}