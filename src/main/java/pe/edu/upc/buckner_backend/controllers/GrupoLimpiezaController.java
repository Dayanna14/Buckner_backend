package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.GrupoLimpiezaDTO;
import pe.edu.upc.buckner_backend.entities.GrupoLimpieza;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IGrupoLimpiezaService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/grupos-limpieza")
public class GrupoLimpiezaController {
    private final IGrupoLimpiezaService glS;

    public GrupoLimpiezaController(IGrupoLimpiezaService glS) {
        this.glS = glS;
    }

    @PostMapping
    public ResponseEntity<GrupoLimpiezaDTO> registrar(@Valid @RequestBody GrupoLimpiezaDTO dto) {
        if (dto.getFechaFin() != null && dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            throw new BusinessException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }
        GrupoLimpieza x = new GrupoLimpieza();
        x.setNombre(dto.getNombre());
        x.setFechaInicio(dto.getFechaInicio());
        x.setFechaFin(dto.getFechaFin());
        x.setEsfuerzoTotal(dto.getEsfuerzoTotal());

        glS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdGrupo())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<GrupoLimpiezaDTO>> listar() {
        return ResponseEntity.ok(glS.list().stream().map(this::mapToDTO).toList());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<GrupoLimpiezaDTO> buscarId(@PathVariable Long id) {
        GrupoLimpieza x = glS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El grupo de limpieza no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/vigentes")
    public ResponseEntity<List<GrupoLimpiezaDTO>> listarVigentes() {
        return ResponseEntity.ok(glS.listarVigentes().stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<GrupoLimpiezaDTO> actualizar(@Valid @RequestBody GrupoLimpiezaDTO dto) {
        if (dto.getFechaFin() != null && dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            throw new BusinessException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }
        GrupoLimpieza existente = glS.listId(dto.getIdGrupo())
                .orElseThrow(() -> new ResourceNotFoundException("El grupo de limpieza con id " + dto.getIdGrupo() + " no existe."));

        existente.setNombre(dto.getNombre());
        existente.setFechaInicio(dto.getFechaInicio());
        existente.setFechaFin(dto.getFechaFin());
        existente.setEsfuerzoTotal(dto.getEsfuerzoTotal());

        glS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        GrupoLimpieza x = glS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El grupo de limpieza no existe."));
        glS.delete(x.getIdGrupo());
        return ResponseEntity.noContent().build();
    }

    private GrupoLimpiezaDTO mapToDTO(GrupoLimpieza x) {
        GrupoLimpiezaDTO dto = new GrupoLimpiezaDTO();
        dto.setIdGrupo(x.getIdGrupo());
        dto.setNombre(x.getNombre());
        dto.setFechaInicio(x.getFechaInicio());
        dto.setFechaFin(x.getFechaFin());
        dto.setEsfuerzoTotal(x.getEsfuerzoTotal());
        return dto;
    }
}
