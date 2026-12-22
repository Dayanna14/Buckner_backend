package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upc.buckner_backend.entities.Role;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IUsersRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class UsersServiceImplement implements IUsersService {
    private final IUsersRepository uR;
    private final PasswordEncoder passwordEncoder;

    public UsersServiceImplement(IUsersRepository uR, PasswordEncoder passwordEncoder) {
        this.uR = uR;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void insert(Users user) {
        // Cifra la contraseña con BCrypt antes de guardar en PostgreSQL
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        uR.save(user);
    }

    @Override
    public List<Users> list() {
        return uR.findAll();
    }

    @Override
    public void update(Users user) {
        // Solo vuelve a cifrar si la contraseña enviada no está ya en formato BCrypt
        if (user.getPassword() != null && !user.getPassword().startsWith("$2a$")) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        uR.save(user);
    }

    @Override
    public void delete(Long id) {
        uR.deleteById(id);
    }

    @Override
    public Optional<Users> listId(Long id) {
        return uR.findById(id);
    }

    @Override
    public Optional<Users> buscarPorUsername(String username) {
        return uR.findByUsername(username);
    }

    @Override
    public List<Users> listarActivas() {
        return uR.findByEnabledTrueOrderByApodo();
    }

    @Override
    public List<Users> listarBeneficiariasActivas() {
        return uR.findBeneficiariasActivas();
    }


    @Override
    public List<Users> listarBeneficiariasActivasPorIngreso() {
        return uR.findBeneficiariasActivasPorIngreso();
    }

    @Override
    public List<Users> buscarPorApodo(String apodo) {
        return uR.findByApodoContainingIgnoreCaseOrderByApodo(apodo);
    }

    @Override
    public List<Users> listarInduccionPendiente() {
        return uR.findByEnabledTrueAndInduccionCompletaFalseOrderByFechaIngresoAsc();
    }

    @Override
    public List<Users> listarEgresosVencidos(LocalDate fecha) {
        return uR.findByEnabledTrueAndFechaEgresoLessThanEqual(fecha);
    }

    @Override
    public List<Users> buscarPorRolYEstado(String rol, Boolean enabled) {
        return uR.buscarPorRolYEstado(rol, enabled);
    }

    @Override
    public List<Object[]> proximosEgresos(LocalDate hasta) {
        return uR.proximosEgresos(hasta);
    }

    @Override
    public List<Object[]> ingresosYEgresos(LocalDate inicio, LocalDate fin) {
        return uR.ingresosYEgresos(inicio, fin);
    }

    @Override
    public boolean existeUsername(String username, Long idExcluido) {
        return uR.existsByUsernameIgnoreCaseAndIdNot(username, idExcluido == null ? -1L : idExcluido);
    }

    @Override
    public boolean existeEmail(String email, Long idExcluido) {
        return uR.existsByEmailIgnoreCaseAndIdNot(email, idExcluido == null ? -1L : idExcluido);
    }

    @Override
    public int contarHabilitadas(String actividad, LocalDate fecha) {
        return uR.contarHabilitadas(actividad, fecha);
    }
}
