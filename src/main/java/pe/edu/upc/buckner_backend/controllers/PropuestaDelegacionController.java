package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.PropuestaDelegacionDTO;
import pe.edu.upc.buckner_backend.entities.PropuestaDelegacion;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPropuestaDelegacionService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/propuestas-delegacion")
public class PropuestaDelegacionController {
    private final IPropuestaDelegacionService pdS;
    private final IUsersService uS;

    public PropuestaDelegacionController(IPropuestaDelegacionService pdS, IUsersService uS) {
        this.pdS = pdS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<PropuestaDelegacionDTO> registrar(@Valid @RequestBody PropuestaDelegacionDTO dto) {
        Users candidata = uS.listId(dto.getIdCandidata())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdCandidata() + " no existe."));

        Users registradoPor = null;
        if (dto.getIdRegistradoPor() != null) {
            registradoPor = uS.listId(dto.getIdRegistradoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRegistradoPor() + " no existe."));
        }

        PropuestaDelegacion x = new PropuestaDelegacion();
        x.setCandidata(candidata);
        x.setFechaPropuesta(dto.getFechaPropuesta());
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        x.setRegistradoPor(registradoPor);
        x.setObservacion(dto.getObservacion());
        if (x.getEstado() == null) {
            x.setEstado("PENDIENTE");
        }

        pdS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdPropuesta())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @GetMapping
    public ResponseEntity<List<PropuestaDelegacionDTO>> listar() {
        return ResponseEntity.ok(pdS.list().stream().map(this::mapToDTO).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PropuestaDelegacionDTO> buscarId(@PathVariable Long id) {
        PropuestaDelegacion x = pdS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La propuesta de delegación no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<PropuestaDelegacionDTO>> listarPorEstado(@PathVariable String estado) {
        return ResponseEntity.ok(pdS.listarPorEstado(estado).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<PropuestaDelegacionDTO> actualizar(@Valid @RequestBody PropuestaDelegacionDTO dto) {
        PropuestaDelegacion existente = pdS.listId(dto.getIdPropuesta())
                .orElseThrow(() -> new ResourceNotFoundException("La propuesta de delegación con id " + dto.getIdPropuesta() + " no existe."));

        Users candidata = uS.listId(dto.getIdCandidata())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdCandidata() + " no existe."));

        Users registradoPor = null;
        if (dto.getIdRegistradoPor() != null) {
            registradoPor = uS.listId(dto.getIdRegistradoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRegistradoPor() + " no existe."));
        }

        existente.setCandidata(candidata);
        existente.setFechaPropuesta(dto.getFechaPropuesta());
        existente.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        existente.setRegistradoPor(registradoPor);
        existente.setObservacion(dto.getObservacion());
        if (existente.getEstado() == null) {
            existente.setEstado("PENDIENTE");
        }

        pdS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        PropuestaDelegacion x = pdS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La propuesta de delegación no existe."));
        pdS.delete(x.getIdPropuesta());
        return ResponseEntity.noContent().build();
    }

    private PropuestaDelegacionDTO mapToDTO(PropuestaDelegacion x) {
        PropuestaDelegacionDTO dto = new PropuestaDelegacionDTO();
        dto.setIdPropuesta(x.getIdPropuesta());
        dto.setIdCandidata(x.getCandidata().getId());
        dto.setApodoCandidata(x.getCandidata().getApodo());
        dto.setFechaPropuesta(x.getFechaPropuesta());
        dto.setEstado(x.getEstado());
        if (x.getRegistradoPor() != null) {
            dto.setIdRegistradoPor(x.getRegistradoPor().getId());
            dto.setApodoRegistradoPor(x.getRegistradoPor().getApodo());
        }
        dto.setObservacion(x.getObservacion());
        return dto;
    }
}
