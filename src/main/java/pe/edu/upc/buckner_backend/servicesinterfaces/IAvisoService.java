package pe.edu.upc.buckner_backend.servicesinterfaces;

import java.time.LocalDate;
import pe.edu.upc.buckner_backend.entities.Aviso;

import java.util.List;
import java.util.Optional;

public interface IAvisoService {
    // CRUD
    public void insert(Aviso aviso);
    public List<Aviso> list();
    public void delete(Long id);
    public Optional<Aviso> listId(Long id);
    public void update(Aviso aviso);
    public List<Aviso> listarActivos();
    public List<Aviso> listarPorTipo(String tipo);

    public List<Aviso> buscar(LocalDate inicio, LocalDate fin, Long idAutora, boolean incluirRetirados);
}
