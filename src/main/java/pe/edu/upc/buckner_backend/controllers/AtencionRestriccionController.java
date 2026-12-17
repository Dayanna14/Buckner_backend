package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.AtencionRestriccionDTO;
import pe.edu.upc.buckner_backend.entities.AtencionRestriccion;
import pe.edu.upc.buckner_backend.entities.PlatoMenu;
import pe.edu.upc.buckner_backend.entities.RestriccionAlimentaria;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAtencionRestriccionService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPlatoMenuService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IRestriccionAlimentariaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.time.LocalDateTime;
import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
@RequestMapping("/api/atenciones-restriccion")
public class AtencionRestriccionController {
    private final IAtencionRestriccionService arS;
    private final IPlatoMenuService pmS;
    private final IRestriccionAlimentariaService raS;
    private final IUsersService uS;

    public AtencionRestriccionController(IAtencionRestriccionService arS, IPlatoMenuService pmS, IRestriccionAlimentariaService raS, IUsersService uS) {
        this.arS = arS;
        this.pmS = pmS;
        this.raS = raS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<AtencionRestriccionDTO> registrar(@Valid @RequestBody AtencionRestriccionDTO dto) {
        if (arS.existe(dto.getIdPlatoMenu(), dto.getIdRestriccion())) {
            throw new BusinessException("Esa restricción ya tiene una atención registrada para este plato.");
        }

        PlatoMenu platoMenu = pmS.listId(dto.getIdPlatoMenu())
                .orElseThrow(() -> new ResourceNotFoundException("El plato del menú con id " + dto.getIdPlatoMenu() + " no existe."));

        RestriccionAlimentaria restriccion = raS.listId(dto.getIdRestriccion())
                .orElseThrow(() -> new ResourceNotFoundException("La restricción alimentaria con id " + dto.getIdRestriccion() + " no existe."));

        Users registradoPor = uS.listId(dto.getIdRegistradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRegistradoPor() + " no existe."));

        boolean afecta = raS.listarPendientesPorPlatoMenu(platoMenu.getIdPlatoMenu()).stream()
                .anyMatch(r -> r.getIdRestriccion().equals(restriccion.getIdRestriccion()));
        if (!afecta) {
            throw new BusinessException("Esa restricción no choca con los ingredientes de este plato.");
        }

        AtencionRestriccion x = new AtencionRestriccion();
        x.setPlatoMenu(platoMenu);
        x.setRestriccion(restriccion);
        x.setAlternativa(dto.getAlternativa());
        x.setRegistradoPor(registradoPor);
        x.setFechaRegistro(dto.getFechaRegistro());
        if (x.getFechaRegistro() == null) {
            x.setFechaRegistro(LocalDateTime.now());
        }

        arS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdAtencion())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<AtencionRestriccionDTO>> listar() {
        return ResponseEntity.ok(arS.list().stream().map(this::mapToDTO).toList());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<AtencionRestriccionDTO> buscarId(@PathVariable Long id) {
        AtencionRestriccion x = arS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La atención de la restricción no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/plato-menu/{idPlatoMenu}")
    public ResponseEntity<List<AtencionRestriccionDTO>> listarPorPlatoMenu(@PathVariable Long idPlatoMenu) {
        return ResponseEntity.ok(arS.listarPorPlatoMenu(idPlatoMenu).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<AtencionRestriccionDTO> actualizar(@Valid @RequestBody AtencionRestriccionDTO dto) {
        AtencionRestriccion existente = arS.listId(dto.getIdAtencion())
                .orElseThrow(() -> new ResourceNotFoundException("La atención de la restricción con id " + dto.getIdAtencion() + " no existe."));

        PlatoMenu platoMenu = pmS.listId(dto.getIdPlatoMenu())
                .orElseThrow(() -> new ResourceNotFoundException("El plato del menú con id " + dto.getIdPlatoMenu() + " no existe."));

        RestriccionAlimentaria restriccion = raS.listId(dto.getIdRestriccion())
                .orElseThrow(() -> new ResourceNotFoundException("La restricción alimentaria con id " + dto.getIdRestriccion() + " no existe."));

        Users registradoPor = uS.listId(dto.getIdRegistradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRegistradoPor() + " no existe."));

        existente.setPlatoMenu(platoMenu);
        existente.setRestriccion(restriccion);
        existente.setAlternativa(dto.getAlternativa());
        existente.setRegistradoPor(registradoPor);
        existente.setFechaRegistro(dto.getFechaRegistro());
        if (existente.getFechaRegistro() == null) {
            existente.setFechaRegistro(LocalDateTime.now());
        }

        arS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        AtencionRestriccion x = arS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La atención de la restricción no existe."));
        arS.delete(x.getIdAtencion());
        return ResponseEntity.noContent().build();
    }

    private AtencionRestriccionDTO mapToDTO(AtencionRestriccion x) {
        AtencionRestriccionDTO dto = new AtencionRestriccionDTO();
        dto.setIdAtencion(x.getIdAtencion());
        dto.setIdPlatoMenu(x.getPlatoMenu().getIdPlatoMenu());
        dto.setIdRestriccion(x.getRestriccion().getIdRestriccion());
        dto.setAlternativa(x.getAlternativa());
        dto.setIdRegistradoPor(x.getRegistradoPor().getId());
        dto.setApodoRegistradoPor(x.getRegistradoPor().getApodo());
        dto.setFechaRegistro(x.getFechaRegistro());
        return dto;
    }
}
