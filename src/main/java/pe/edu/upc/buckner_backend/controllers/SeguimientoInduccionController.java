package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.SeguimientoInduccionDTO;
import pe.edu.upc.buckner_backend.entities.SeguimientoInduccion;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.ISeguimientoInduccionService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/seguimientos-induccion")
public class SeguimientoInduccionController {
    private final ISeguimientoInduccionService siS;
    private final IUsersService uS;

    public SeguimientoInduccionController(ISeguimientoInduccionService siS, IUsersService uS) {
        this.siS = siS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<SeguimientoInduccionDTO> registrar(@Valid @RequestBody SeguimientoInduccionDTO dto) {
        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdUsuario() + " no existe."));

        Users registradoPor = null;
        if (dto.getIdRegistradoPor() != null) {
            registradoPor = uS.listId(dto.getIdRegistradoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRegistradoPor() + " no existe."));
        }

        SeguimientoInduccion x = new SeguimientoInduccion();
        x.setUsuario(usuario);
        x.setFecha(dto.getFecha());
        x.setActividad(dto.getActividad());
        x.setObservacion(dto.getObservacion());
        x.setRegistradoPor(registradoPor);

        siS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdSeguimiento())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    @GetMapping
    public ResponseEntity<List<SeguimientoInduccionDTO>> listar() {
        return ResponseEntity.ok(siS.list().stream().map(this::mapToDTO).toList());
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    @GetMapping("/{id}")
    public ResponseEntity<SeguimientoInduccionDTO> buscarId(@PathVariable Long id) {
        SeguimientoInduccion x = siS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El seguimiento de inducción no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<SeguimientoInduccionDTO>> listarPorUsuario(@PathVariable Long idUsuario) {
        return ResponseEntity.ok(siS.listarPorUsuario(idUsuario).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<SeguimientoInduccionDTO> actualizar(@Valid @RequestBody SeguimientoInduccionDTO dto) {
        SeguimientoInduccion existente = siS.listId(dto.getIdSeguimiento())
                .orElseThrow(() -> new ResourceNotFoundException("El seguimiento de inducción con id " + dto.getIdSeguimiento() + " no existe."));

        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdUsuario() + " no existe."));

        Users registradoPor = null;
        if (dto.getIdRegistradoPor() != null) {
            registradoPor = uS.listId(dto.getIdRegistradoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRegistradoPor() + " no existe."));
        }

        existente.setUsuario(usuario);
        existente.setFecha(dto.getFecha());
        existente.setActividad(dto.getActividad());
        existente.setObservacion(dto.getObservacion());
        existente.setRegistradoPor(registradoPor);

        siS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        SeguimientoInduccion x = siS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El seguimiento de inducción no existe."));
        siS.delete(x.getIdSeguimiento());
        return ResponseEntity.noContent().build();
    }

    private SeguimientoInduccionDTO mapToDTO(SeguimientoInduccion x) {
        SeguimientoInduccionDTO dto = new SeguimientoInduccionDTO();
        dto.setIdSeguimiento(x.getIdSeguimiento());
        dto.setIdUsuario(x.getUsuario().getId());
        dto.setApodoUsuario(x.getUsuario().getApodo());
        dto.setFecha(x.getFecha());
        dto.setActividad(x.getActividad());
        dto.setObservacion(x.getObservacion());
        if (x.getRegistradoPor() != null) {
            dto.setIdRegistradoPor(x.getRegistradoPor().getId());
            dto.setApodoRegistradoPor(x.getRegistradoPor().getApodo());
        }
        return dto;
    }
}
