package pe.edu.upc.buckner_backend.controllers;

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
import java.time.LocalDate;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/users")
public class UsersController {
    private final ModelMapper modelMapper;
    private final IUsersService uS;
    private final IRoleService rS;
    private final IParticipacionActividadService paS;

    public UsersController(ModelMapper modelMapper, IUsersService uS, IRoleService rS, IParticipacionActividadService paS) {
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
                .map(user -> modelMapper.map(user, UsersDTOList.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<UsersDTOList> buscarId(@PathVariable Long id) {
        Users user = uS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la usuaria con el id: " + id));

        UsersDTOList responseDTO = modelMapper.map(user, UsersDTOList.class);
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

        if (uS.list().stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(dto.getEmail()))) {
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

        if (uS.list().stream().anyMatch(u -> !u.getId().equals(existente.getId())
                && u.getUsername().equalsIgnoreCase(dto.getUsername()))) {
            throw new BusinessException("El nombre de usuario '" + dto.getUsername() + "' ya está en uso.");
        }
        if (uS.list().stream().anyMatch(u -> !u.getId().equals(existente.getId())
                && u.getEmail().equalsIgnoreCase(dto.getEmail()))) {
            throw new BusinessException("El correo '" + dto.getEmail() + "' ya está registrado.");
        }

        existente.setUsername(dto.getUsername());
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
                .map(user -> modelMapper.map(user, UsersDTOList.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/induccion-pendiente")
    public ResponseEntity<List<UsersDTOList>> listarInduccionPendiente() {
        List<UsersDTOList> lista = uS.listarInduccionPendiente()
                .stream()
                .map(user -> modelMapper.map(user, UsersDTOList.class))
                .toList();

        return ResponseEntity.ok(lista);
    }
}
