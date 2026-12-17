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
}
