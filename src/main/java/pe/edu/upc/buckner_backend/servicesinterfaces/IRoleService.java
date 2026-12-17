package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.Role;

import java.util.List;
import java.util.Optional;

public interface IRoleService {
    // CRUD
    public void insert(Role role);
    public List<Role> list();
    public void update(Role role);
    public void delete(Long id);
    public Optional<Role> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<Role> listarPorUsuario(Long idUsuario);
    public List<Role> listarPorRol(String rol);
    public boolean existeRolEnUsuario(Long idUsuario, String rol);
    public boolean existeDelegadaActiva();
}
