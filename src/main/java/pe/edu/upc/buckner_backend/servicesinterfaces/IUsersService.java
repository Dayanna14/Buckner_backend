package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.Users;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IUsersService {
    // CRUD
    public void insert(Users user);
    public List<Users> list();
    public void update(Users user);
    public void delete(Long id);
    public Optional<Users> listId(Long id);

    // Métodos personalizados de RedBeca
    public Optional<Users> buscarPorUsername(String username);
    public List<Users> listarActivas();
    public List<Users> listarBeneficiariasActivas();
    public List<Users> listarBeneficiariasActivasPorIngreso();
    public List<Users> buscarPorApodo(String apodo);
    public List<Users> listarInduccionPendiente();
    public List<Users> listarEgresosVencidos(LocalDate fecha);

    public List<Users> buscarPorRolYEstado(String rol, Boolean enabled);

    public List<Object[]> proximosEgresos(LocalDate hasta);

    public List<Object[]> ingresosYEgresos(LocalDate inicio, LocalDate fin);

    public boolean existeUsername(String username, Long idExcluido);
    public boolean existeEmail(String email, Long idExcluido);

    public int contarHabilitadas(String actividad, LocalDate fecha);
}
