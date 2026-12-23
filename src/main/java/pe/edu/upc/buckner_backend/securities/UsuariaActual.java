package pe.edu.upc.buckner_backend.securities;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.util.Optional;

// Datos de la usuaria que inició sesión (el "sub" del token JWT es su username).
// Sirve para las operaciones "según asignación" de la matriz de permisos (tabla 6.3).
@Component
public class UsuariaActual {
    private final IUsersService uS;

    public UsuariaActual(IUsersService uS) {
        this.uS = uS;
    }

    public Optional<Users> obtener() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        return uS.buscarPorUsername(auth.getName());
    }

    public boolean esAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream().anyMatch(a -> "ADMIN".equals(a.getAuthority()));
    }

    public boolean tieneRol(String rol) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream().anyMatch(a -> rol.equals(a.getAuthority()));
    }

    // La administración, o la usuaria indicada
    public boolean esDuenaOAdmin(Users duena) {
        if (esAdmin()) {
            return true;
        }
        Long id = idActual();
        return duena != null && id != null && id.equals(duena.getId());
    }

    public Long idActual() {
        return obtener().map(Users::getId).orElse(null);
    }

    // ADMIN siempre puede; las demás solo si son la usuaria indicada
    public void exigir(Users permitida, String mensaje) {
        if (esAdmin()) {
            return;
        }
        Long id = obtener().map(Users::getId).orElse(null);
        if (permitida == null || id == null || !id.equals(permitida.getId())) {
            throw new AccessDeniedException(mensaje);
        }
    }
}
