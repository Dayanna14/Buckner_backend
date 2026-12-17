package pe.edu.upc.buckner_backend.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import pe.edu.upc.buckner_backend.entities.Role;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.servicesinterfaces.IRoleService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.time.LocalDate;

// Con la seguridad activa, solo ADMIN puede habilitar cuentas y dar roles.
// Si la base no tiene ninguna ADMIN, se crea una con los datos de las variables de entorno
// REDBECA_ADMIN_USERNAME, REDBECA_ADMIN_PASSWORD y REDBECA_ADMIN_EMAIL (nunca escritos en el código).
@Component
public class AdminInicial implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInicial.class);

    private final IUsersService uS;
    private final IRoleService rS;

    @Value("${REDBECA_ADMIN_USERNAME:}")
    private String username;
    @Value("${REDBECA_ADMIN_PASSWORD:}")
    private String password;
    @Value("${REDBECA_ADMIN_EMAIL:}")
    private String email;

    public AdminInicial(IUsersService uS, IRoleService rS) {
        this.uS = uS;
        this.rS = rS;
    }

    @Override
    public void run(String... args) {
        if (!rS.listarPorRol("ADMIN").isEmpty()) {
            return;
        }
        if (username.isBlank() || password.isBlank() || email.isBlank()) {
            log.warn("No hay ninguna usuaria ADMIN. Define REDBECA_ADMIN_USERNAME, REDBECA_ADMIN_PASSWORD y REDBECA_ADMIN_EMAIL para crear la primera.");
            return;
        }
        if (uS.buscarPorUsername(username).isPresent()) {
            log.warn("La usuaria {} ya existe pero no es ADMIN: asígnale el rol desde la base de datos.", username);
            return;
        }
        Users admin = new Users();
        admin.setUsername(username);
        admin.setPassword(password); // UsersServiceImplement.insert la cifra con BCrypt
        admin.setEmail(email);
        admin.setApodo("Administradora");
        admin.setEnabled(true);
        admin.setDebeCambiarPassword(true);
        admin.setFechaIngreso(LocalDate.now());
        uS.insert(admin);

        Role rol = new Role();
        rol.setRol("ADMIN");
        rol.setUser(admin);
        rS.insert(rol);
        log.info("Se creó la primera usuaria ADMIN: {}", username);
    }
}
