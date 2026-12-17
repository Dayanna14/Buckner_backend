package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.HistorialEntregaDTO;
import pe.edu.upc.buckner_backend.entities.EntregaLimpieza;
import pe.edu.upc.buckner_backend.entities.HistorialEntrega;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IEntregaLimpiezaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IHistorialEntregaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.time.LocalDateTime;
import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/historial-entregas")
public class HistorialEntregaController {
    private final IHistorialEntregaService heS;
    private final IEntregaLimpiezaService elS;
    private final IUsersService uS;

    public HistorialEntregaController(IHistorialEntregaService heS, IEntregaLimpiezaService elS, IUsersService uS) {
        this.heS = heS;
        this.elS = elS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<HistorialEntregaDTO> registrar(@Valid @RequestBody HistorialEntregaDTO dto) {
        EntregaLimpieza entrega = elS.listId(dto.getIdEntrega())
                .orElseThrow(() -> new ResourceNotFoundException("La entrega de limpieza con id " + dto.getIdEntrega() + " no existe."));

        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdUsuario() + " no existe."));

        HistorialEntrega x = new HistorialEntrega();
        x.setEntrega(entrega);
        x.setEstadoAnterior(dto.getEstadoAnterior() == null ? null : dto.getEstadoAnterior().toUpperCase());
        x.setEstadoNuevo(dto.getEstadoNuevo() == null ? null : dto.getEstadoNuevo().toUpperCase());
        x.setObservacion(dto.getObservacion());
        x.setUsuario(usuario);
        x.setFecha(dto.getFecha());
        if (x.getFecha() == null) {
            x.setFecha(LocalDateTime.now());
        }

        heS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdHistorial())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @GetMapping
    public ResponseEntity<List<HistorialEntregaDTO>> listar() {
        return ResponseEntity.ok(heS.list().stream().map(this::mapToDTO).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<HistorialEntregaDTO> buscarId(@PathVariable Long id) {
        HistorialEntrega x = heS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El historial de entrega no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @GetMapping("/entrega/{idEntrega}")
    public ResponseEntity<List<HistorialEntregaDTO>> listarPorEntrega(@PathVariable Long idEntrega) {
        return ResponseEntity.ok(heS.listarPorEntrega(idEntrega).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<HistorialEntregaDTO> actualizar(@Valid @RequestBody HistorialEntregaDTO dto) {
        HistorialEntrega existente = heS.listId(dto.getIdHistorial())
                .orElseThrow(() -> new ResourceNotFoundException("El historial de entrega con id " + dto.getIdHistorial() + " no existe."));

        EntregaLimpieza entrega = elS.listId(dto.getIdEntrega())
                .orElseThrow(() -> new ResourceNotFoundException("La entrega de limpieza con id " + dto.getIdEntrega() + " no existe."));

        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdUsuario() + " no existe."));

        existente.setEntrega(entrega);
        existente.setEstadoAnterior(dto.getEstadoAnterior() == null ? null : dto.getEstadoAnterior().toUpperCase());
        existente.setEstadoNuevo(dto.getEstadoNuevo() == null ? null : dto.getEstadoNuevo().toUpperCase());
        existente.setObservacion(dto.getObservacion());
        existente.setUsuario(usuario);
        existente.setFecha(dto.getFecha());
        if (existente.getFecha() == null) {
            existente.setFecha(LocalDateTime.now());
        }

        heS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        HistorialEntrega x = heS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El historial de entrega no existe."));
        heS.delete(x.getIdHistorial());
        return ResponseEntity.noContent().build();
    }

    private HistorialEntregaDTO mapToDTO(HistorialEntrega x) {
        HistorialEntregaDTO dto = new HistorialEntregaDTO();
        dto.setIdHistorial(x.getIdHistorial());
        dto.setIdEntrega(x.getEntrega().getIdEntrega());
        dto.setEstadoAnterior(x.getEstadoAnterior());
        dto.setEstadoNuevo(x.getEstadoNuevo());
        dto.setObservacion(x.getObservacion());
        dto.setIdUsuario(x.getUsuario().getId());
        dto.setApodoUsuario(x.getUsuario().getApodo());
        dto.setFecha(x.getFecha());
        return dto;
    }
}
