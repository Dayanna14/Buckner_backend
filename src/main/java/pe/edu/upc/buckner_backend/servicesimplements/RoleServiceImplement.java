package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Role;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IRoleRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IRoleService;

import java.util.List;
import java.util.Optional;

@Service
public class RoleServiceImplement implements IRoleService {
    private final IRoleRepository rR;

    public RoleServiceImplement(IRoleRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(Role role) {
        rR.save(role);
    }

    @Override
    public List<Role> list() {
        return rR.findAll();
    }

    @Override
    public void update(Role role) {
        rR.save(role);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<Role> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<Role> listarPorUsuario(Long idUsuario) {
        return rR.findByUser_Id(idUsuario);
    }

    @Override
    public List<Role> listarPorRol(String rol) {
        return rR.findByRol(rol);
    }

    @Override
    public boolean existeRolEnUsuario(Long idUsuario, String rol) {
        return rR.existsByUser_IdAndRol(idUsuario, rol);
    }

    @Override
    public boolean existeDelegadaActiva() {
        return rR.existsByRolAndUser_EnabledTrue("DELEGADA");
    }
}
