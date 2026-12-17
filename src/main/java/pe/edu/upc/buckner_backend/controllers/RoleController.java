package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.RoleDTO;
import pe.edu.upc.buckner_backend.entities.Role;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IRoleService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/roles")
public class RoleController {
    private final ModelMapper modelMapper;
    private final IRoleService rS;
    private final IUsersService uS;

    public RoleController(ModelMapper modelMapper, IRoleService rS, IUsersService uS) {
        this.modelMapper = modelMapper;
        this.rS = rS;
        this.uS = uS;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<RoleDTO>> listar() {
        List<RoleDTO> lista = rS.list()
                .stream()
                .map(r -> {
                    RoleDTO dto = modelMapper.map(r, RoleDTO.class);
                    dto.setUserId(r.getUser().getId());
                    return dto;
                })
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PostMapping
    public ResponseEntity<RoleDTO> registrar(@Valid @RequestBody RoleDTO dto) {
        Users user = uS.listId(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria no existe."));

        String rolNormalizado = dto.getRol().toUpperCase();

        if (rS.existeRolEnUsuario(user.getId(), rolNormalizado)) {
            throw new BusinessException("La usuaria ya tiene asignado el rol " + rolNormalizado);
        }

        if ("DELEGADA".equals(rolNormalizado) && rS.existeDelegadaActiva()) {
            throw new BusinessException("Ya existe una DELEGADA activa en la residencia.");
        }

        Role role = new Role();
        role.setRol(rolNormalizado);
        role.setUser(user);

        rS.insert(role);

        RoleDTO responseDTO = modelMapper.map(role, RoleDTO.class);
        responseDTO.setUserId(user.getId());

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(role.getId())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Role role = rS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El rol no existe."));

        rS.delete(role.getId());
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<RoleDTO>> listarPorUsuario(@PathVariable Long idUsuario) {
        List<RoleDTO> lista = rS.listarPorUsuario(idUsuario)
                .stream()
                .map(r -> {
                    RoleDTO dto = modelMapper.map(r, RoleDTO.class);
                    dto.setUserId(r.getUser().getId());
                    return dto;
                })
                .toList();

        return ResponseEntity.ok(lista);
    }
}
