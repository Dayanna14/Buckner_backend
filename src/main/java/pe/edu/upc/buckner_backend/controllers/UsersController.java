package pe.edu.upc.buckner_backend.controllers;

import pe.edu.upc.buckner_backend.dtos.CambioPasswordDTO;
import pe.edu.upc.buckner_backend.dtos.CumpleanosDTO;
import pe.edu.upc.buckner_backend.dtos.PreferenciasDTO;

import pe.edu.upc.buckner_backend.dtos.LoginResponseDTO;

import org.springframework.security.core.GrantedAuthority;

import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.security.core.userdetails.UserDetailsService;

import pe.edu.upc.buckner_backend.securities.JwtTokenService;

import pe.edu.upc.buckner_backend.securities.UsuariaActual;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.UsersDTOInsert;
import pe.edu.upc.buckner_backend.dtos.UsersDTOList;
import pe.edu.upc.buckner_backend.entities.ParticipacionActividad;
import pe.edu.upc.buckner_backend.entities.Role;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IParticipacionActividadService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IRoleService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.MonthDay;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/users")
public class UsersController {
    private final PasswordEncoder passwordEncoder;
    private final UsuariaActual usuariaActual;
    private final JwtTokenService jwtTokenService;
    private final UserDetailsService userDetailsService;
    private final ModelMapper modelMapper;
    private final IUsersService uS;
    private final IRoleService rS;
    private final IParticipacionActividadService paS;

    public UsersController(ModelMapper modelMapper, IUsersService uS, IRoleService rS, IParticipacionActividadService paS, PasswordEncoder passwordEncoder, UsuariaActual usuariaActual,
                           JwtTokenService jwtTokenService, UserDetailsService userDetailsService) {
        this.passwordEncoder = passwordEncoder;
        this.usuariaActual = usuariaActual;
        this.jwtTokenService = jwtTokenService;
        this.userDetailsService = userDetailsService;
        this.modelMapper = modelMapper;
        this.uS = uS;
        this.rS = rS;
        this.paS = paS;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<UsersDTOList>> listar() {
        List<UsersDTOList> lista = uS.list()
                .stream()
                .map(user -> protegerCorreo(modelMapper.map(user, UsersDTOList.class)))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<UsersDTOList> buscarId(@PathVariable Long id) {
        Users user = uS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la usuaria con el id: " + id));

        UsersDTOList responseDTO = protegerCorreo(modelMapper.map(user, UsersDTOList.class));
        return ResponseEntity.ok(responseDTO);
    }

    // Registro público: la cuenta nace desactivada hasta que ADMIN la habilite
    @PreAuthorize("permitAll()")
    @PostMapping
    public ResponseEntity<UsersDTOList> registrar(@Valid @RequestBody UsersDTOInsert dto) {

        // 1. Validar que el username no exista (AGREGAR AQUÍ)
        if (uS.buscarPorUsername(dto.getUsername()).isPresent()) {
            throw new BusinessException("El nombre de usuario '" + dto.getUsername() + "' ya está en uso.");
        }

        if (uS.existeEmail(dto.getEmail(), null)) {
            throw new BusinessException("El correo '" + dto.getEmail() + "' ya está registrado.");
        }

        Users user = modelMapper.map(dto, Users.class);

        // 2. Si es auto-registro de becaria, nace desactivada hasta que la Asistenta la apruebe
        // (Si la crea la Asistenta directamente, puedes dejar dto.getEnabled())
        user.setEnabled(false);

        uS.insert(user);

        // Regla RedBeca: Toda residente nueva recibe automáticamente el rol USUARIA
        Role rolBase = new Role();
        rolBase.setRol("USUARIA");
        rolBase.setUser(user);
        rS.insert(rolBase);

        // Regla RedBeca: Se inicializan las 4 actividades activas por defecto
        List<String> actividades = List.of("LIMPIEZA", "COCINA", "COMPRAS", "BASURA");
        for (String act : actividades) {
            ParticipacionActividad pa = new ParticipacionActividad();
            pa.setTipoActividad(act);
            pa.setActiva(true);
            pa.setUser(user);
            paS.insert(pa);
        }

        UsersDTOList responseDTO = modelMapper.map(user, UsersDTOList.class);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(user.getId())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    @PutMapping
    public ResponseEntity<UsersDTOList> actualizar(@Valid @RequestBody UsersDTOInsert dto) {
        Users existente = uS.listId(dto.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No existe la usuaria con el id: " + dto.getId()));

        if (uS.existeUsername(dto.getUsername(), existente.getId())) {
            throw new BusinessException("El nombre de usuario '" + dto.getUsername() + "' ya está en uso.");
        }
        if (uS.existeEmail(dto.getEmail(), existente.getId())) {
            throw new BusinessException("El correo '" + dto.getEmail() + "' ya está registrado.");
        }

        existente.setUsername(dto.getUsername());
        // Si ADMIN escribe una contraseña nueva, es temporal: la usuaria deberá cambiarla al entrar
        if (dto.getPassword() != null && !dto.getPassword().startsWith("$2a$")
                && !passwordEncoder.matches(dto.getPassword(), existente.getPassword())) {
            existente.setDebeCambiarPassword(true);
        }
        existente.setPassword(dto.getPassword());
        existente.setEnabled(dto.getEnabled());
        existente.setApodo(dto.getApodo());
        existente.setEmail(dto.getEmail());
        existente.setFechaIngreso(dto.getFechaIngreso());
        existente.setFechaEgreso(dto.getFechaEgreso());
        existente.setAceptaNotificaciones(dto.getAceptaNotificaciones());
        existente.setAceptaCorreo(dto.getAceptaCorreo());
        existente.setInduccionCompleta(dto.getInduccionCompleta());
        existente.setFechaInduccion(dto.getFechaInduccion());

        uS.update(existente);

        UsersDTOList responseDTO = modelMapper.map(existente, UsersDTOList.class);
        return ResponseEntity.ok(responseDTO);
    }

    // La usuaria cambia su propia contraseña (también la temporal del primer ingreso). Devuelve un token nuevo.
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/mi-contrasena")
    public ResponseEntity<LoginResponseDTO> cambiarMiPassword(@Valid @RequestBody CambioPasswordDTO dto) {
        Users yo = usuariaActual.obtener()
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la usuaria de la sesión."));

        if (dto.getPasswordActual() == null || !passwordEncoder.matches(dto.getPasswordActual(), yo.getPassword())) {
            throw new BusinessException("La contraseña actual no es correcta.");
        }
        if (passwordEncoder.matches(dto.getPasswordNueva(), yo.getPassword())) {
            throw new BusinessException("La contraseña nueva debe ser diferente de la actual.");
        }
        if (dto.getPasswordNueva().equalsIgnoreCase(yo.getUsername())) {
            throw new BusinessException("La contraseña no puede ser igual a tu usuario.");
        }

        yo.setPassword(dto.getPasswordNueva());   // UsersServiceImplement la cifra con BCrypt
        yo.setDebeCambiarPassword(false);
        uS.update(yo);

        UserDetails detalles = userDetailsService.loadUserByUsername(yo.getUsername());
        List<String> roles = detalles.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        return ResponseEntity.ok(new LoginResponseDTO(jwtTokenService.generateToken(detalles, false), yo.getUsername(), roles, false));
    }

    // La usuaria cambia sus propias preferencias desde "Mi perfil" (solo las suyas)
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/mis-preferencias")
    public ResponseEntity<UsersDTOList> cambiarMisPreferencias(@Valid @RequestBody PreferenciasDTO dto) {
        Users yo = usuariaActual.obtener()
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la usuaria de la sesión."));

        if (!Boolean.TRUE.equals(yo.getEnabled())) {
            throw new BusinessException("Tu cuenta no está activa.");
        }

        yo.setAceptaNotificaciones(dto.getAceptaNotificaciones());
        yo.setAceptaCorreo(dto.getAceptaCorreo());
        uS.update(yo);   // la contraseña ya está cifrada: no se vuelve a cifrar

        UsersDTOList responseDTO = modelMapper.map(yo, UsersDTOList.class);
        return ResponseEntity.ok(responseDTO);
    }

    // Cumpleaños (día y mes): cada una pone el suyo desde "Mi perfil"; ADMIN puede poner el de cualquiera
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}/cumpleanos")
    public ResponseEntity<UsersDTOList> cambiarCumpleanos(@PathVariable Long id, @Valid @RequestBody CumpleanosDTO dto) {
        Users user = uS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la usuaria con el id: " + id));
        usuariaActual.exigir(user, "Solo puedes cambiar tu propio cumpleaños.");

        String valor = dto.getCumpleanos() == null || dto.getCumpleanos().isBlank() ? null : dto.getCumpleanos();
        if (valor != null) {
            try {
                MonthDay.parse("--" + valor);   // descarta fechas que no existen, como 02-30
            } catch (DateTimeException ex) {
                throw new BusinessException("Esa fecha no existe. Revisa el día y el mes.");
            }
        }
        user.setCumpleanos(valor);
        uS.update(user);   // la contraseña ya está cifrada: no se vuelve a cifrar
        return ResponseEntity.ok(protegerCorreo(modelMapper.map(user, UsersDTOList.class)));
    }

    // ADMIN pone una contraseña temporal (por ejemplo, si una usuaria la olvidó)
    @PutMapping("/{id}/restablecer-contrasena")
    public ResponseEntity<Void> restablecerPassword(@PathVariable Long id, @Valid @RequestBody CambioPasswordDTO dto) {
        Users user = uS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la usuaria con el id: " + id));
        user.setPassword(dto.getPasswordNueva());
        user.setDebeCambiarPassword(true);
        uS.update(user);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Users user = uS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la usuaria con el id: " + id));

        // Baja lógica recomendada en RedBeca para no perder historial
        user.setEnabled(false);
        if (user.getFechaEgreso() == null) {
            user.setFechaEgreso(LocalDate.now());
        }
        uS.update(user);

        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/activas")
    public ResponseEntity<List<UsersDTOList>> listarBeneficiariasActivas() {
        List<UsersDTOList> lista = uS.listarBeneficiariasActivas()
                .stream()
                .map(user -> protegerCorreo(modelMapper.map(user, UsersDTOList.class)))
                .toList();

        return ResponseEntity.ok(lista);
    }

    // RF-08 / HU-004: buscar por rol (ADMIN, DELEGADA, USUARIA) y estado (true = activa). Ambos opcionales.
    @GetMapping("/buscar")
    public ResponseEntity<List<UsersDTOList>> buscarPorRolYEstado(@RequestParam(required = false) String rol,
                                                                 @RequestParam(required = false) Boolean enabled) {
        String rolBuscado = rol == null || rol.isBlank() ? null : rol.trim().toUpperCase();
        List<UsersDTOList> lista = uS.buscarPorRolYEstado(rolBuscado, enabled)
                .stream()
                .map(user -> modelMapper.map(user, UsersDTOList.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/induccion-pendiente")
    public ResponseEntity<List<UsersDTOList>> listarInduccionPendiente() {
        List<UsersDTOList> lista = uS.listarInduccionPendiente()
                .stream()
                .map(user -> protegerCorreo(modelMapper.map(user, UsersDTOList.class)))
                .toList();

        return ResponseEntity.ok(lista);
    }

    // Privacidad: el correo de cada usuaria solo lo ven ella misma y la administración
    private UsersDTOList protegerCorreo(UsersDTOList dto) {
        if (!usuariaActual.esAdmin() && !dto.getId().equals(usuariaActual.idActual())) {
            dto.setEmail(null);
        }
        return dto;
    }
}
