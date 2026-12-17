package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.EgresoDTO;
import pe.edu.upc.buckner_backend.entities.Egreso;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IEgresoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/egresos")
public class EgresoController {
    private final IEgresoService eS;
    private final IUsersService uS;

    public EgresoController(IEgresoService eS, IUsersService uS) {
        this.eS = eS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<EgresoDTO> registrar(@Valid @RequestBody EgresoDTO dto) {
        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdUsuario() + " no existe."));

        Users registradoPor = null;
        if (dto.getIdRegistradoPor() != null) {
            registradoPor = uS.listId(dto.getIdRegistradoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRegistradoPor() + " no existe."));
        }

        Egreso x = new Egreso();
        x.setUsuario(usuario);
        x.setFechaProgramada(dto.getFechaProgramada());
        x.setFechaEfectiva(dto.getFechaEfectiva());
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        x.setObservacion(dto.getObservacion());
        x.setRegistradoPor(registradoPor);
        if (x.getEstado() == null) {
            x.setEstado("PROGRAMADO");
        }

        if (usuario.getFechaIngreso() != null && (x.getFechaProgramada().isBefore(usuario.getFechaIngreso())
                || (x.getFechaEfectiva() != null && x.getFechaEfectiva().isBefore(usuario.getFechaIngreso())))) {
            throw new BusinessException("La fecha de egreso no puede ser anterior a la fecha de ingreso (" + usuario.getFechaIngreso() + ").");
        }
        eS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdEgreso())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    @GetMapping
    public ResponseEntity<List<EgresoDTO>> listar() {
        return ResponseEntity.ok(eS.list().stream().map(this::mapToDTO).toList());
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    @GetMapping("/{id}")
    public ResponseEntity<EgresoDTO> buscarId(@PathVariable Long id) {
        Egreso x = eS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El egreso no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<EgresoDTO>> listarPorEstado(@PathVariable String estado) {
        return ResponseEntity.ok(eS.listarPorEstado(estado).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<EgresoDTO> actualizar(@Valid @RequestBody EgresoDTO dto) {
        Egreso existente = eS.listId(dto.getIdEgreso())
                .orElseThrow(() -> new ResourceNotFoundException("El egreso con id " + dto.getIdEgreso() + " no existe."));

        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdUsuario() + " no existe."));

        Users registradoPor = null;
        if (dto.getIdRegistradoPor() != null) {
            registradoPor = uS.listId(dto.getIdRegistradoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRegistradoPor() + " no existe."));
        }

        existente.setUsuario(usuario);
        existente.setFechaProgramada(dto.getFechaProgramada());
        existente.setFechaEfectiva(dto.getFechaEfectiva());
        existente.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        existente.setObservacion(dto.getObservacion());
        existente.setRegistradoPor(registradoPor);
        if (existente.getEstado() == null) {
            existente.setEstado("PROGRAMADO");
        }

        if (usuario.getFechaIngreso() != null && (existente.getFechaProgramada().isBefore(usuario.getFechaIngreso())
                || (existente.getFechaEfectiva() != null && existente.getFechaEfectiva().isBefore(usuario.getFechaIngreso())))) {
            throw new BusinessException("La fecha de egreso no puede ser anterior a la fecha de ingreso (" + usuario.getFechaIngreso() + ").");
        }
        eS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Egreso x = eS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El egreso no existe."));
        eS.delete(x.getIdEgreso());
        return ResponseEntity.noContent().build();
    }

    private EgresoDTO mapToDTO(Egreso x) {
        EgresoDTO dto = new EgresoDTO();
        dto.setIdEgreso(x.getIdEgreso());
        dto.setIdUsuario(x.getUsuario().getId());
        dto.setApodoUsuario(x.getUsuario().getApodo());
        dto.setFechaProgramada(x.getFechaProgramada());
        dto.setFechaEfectiva(x.getFechaEfectiva());
        dto.setEstado(x.getEstado());
        dto.setObservacion(x.getObservacion());
        if (x.getRegistradoPor() != null) {
            dto.setIdRegistradoPor(x.getRegistradoPor().getId());
            dto.setApodoRegistradoPor(x.getRegistradoPor().getApodo());
        }
        return dto;
    }
}
