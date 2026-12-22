package pe.edu.upc.buckner_backend.servicesinterfaces;

import java.time.LocalDate;
import pe.edu.upc.buckner_backend.entities.Egreso;

import java.util.List;
import java.util.Optional;

public interface IEgresoService {
    public void insert(Egreso egreso);
    public List<Egreso> list();
    public void update(Egreso egreso);
    public void delete(Long id);
    public Optional<Egreso> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<Egreso> listarPorEstado(String estado);

    public List<Egreso> listarPorEjecutar(LocalDate fecha);
    public List<Object[]> pendientesDeUsuaria(Long idUsuario, LocalDate desde);
}
