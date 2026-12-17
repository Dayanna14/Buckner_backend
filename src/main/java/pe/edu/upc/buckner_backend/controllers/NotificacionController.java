package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.NotificacionDTO;
import pe.edu.upc.buckner_backend.entities.Notificacion;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.INotificacionService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.time.LocalDateTime;
import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/notificaciones")
public class NotificacionController {
    private final INotificacionService nS;
    private final IUsersService uS;

    public NotificacionController(INotificacionService nS, IUsersService uS) {
        this.nS = nS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<NotificacionDTO> registrar(@Valid @RequestBody NotificacionDTO dto) {
        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdUsuario() + " no existe."));

        Notificacion x = new Notificacion();
        x.setUsuario(usuario);
        x.setTipo(dto.getTipo() == null ? null : dto.getTipo().toUpperCase());
        x.setMensaje(dto.getMensaje());
        x.setFecha(dto.getFecha());
        x.setLeida(dto.getLeida());
        x.setIdEvento(dto.getIdEvento());
        if (x.getFecha() == null) {
            x.setFecha(LocalDateTime.now());
        }
        if (x.getLeida() == null) {
            x.setLeida(false);
        }

        nS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdNotificacion())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @GetMapping
    public ResponseEntity<List<NotificacionDTO>> listar() {
        return ResponseEntity.ok(nS.list().stream().map(this::mapToDTO).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificacionDTO> buscarId(@PathVariable Long id) {
        Notificacion x = nS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La notificación no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @GetMapping("/usuario/{idUsuario}/no-leidas")
    public ResponseEntity<List<NotificacionDTO>> listarNoLeidas(@PathVariable Long idUsuario) {
        return ResponseEntity.ok(nS.listarNoLeidas(idUsuario).stream().map(this::mapToDTO).toList());
    }

    @PutMapping("/{id}/leida")
    public ResponseEntity<NotificacionDTO> marcarLeida(@PathVariable Long id) {
        Notificacion x = nS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La notificación no existe."));
        x.setLeida(true);
        nS.update(x);
        return ResponseEntity.ok(mapToDTO(x));
    }

    @PutMapping
    public ResponseEntity<NotificacionDTO> actualizar(@Valid @RequestBody NotificacionDTO dto) {
        Notificacion existente = nS.listId(dto.getIdNotificacion())
                .orElseThrow(() -> new ResourceNotFoundException("La notificación con id " + dto.getIdNotificacion() + " no existe."));

        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdUsuario() + " no existe."));

        existente.setUsuario(usuario);
        existente.setTipo(dto.getTipo() == null ? null : dto.getTipo().toUpperCase());
        existente.setMensaje(dto.getMensaje());
        existente.setFecha(dto.getFecha());
        existente.setLeida(dto.getLeida());
        existente.setIdEvento(dto.getIdEvento());
        if (existente.getFecha() == null) {
            existente.setFecha(LocalDateTime.now());
        }
        if (existente.getLeida() == null) {
            existente.setLeida(false);
        }

        nS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Notificacion x = nS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La notificación no existe."));
        nS.delete(x.getIdNotificacion());
        return ResponseEntity.noContent().build();
    }

    private NotificacionDTO mapToDTO(Notificacion x) {
        NotificacionDTO dto = new NotificacionDTO();
        dto.setIdNotificacion(x.getIdNotificacion());
        dto.setIdUsuario(x.getUsuario().getId());
        dto.setApodoUsuario(x.getUsuario().getApodo());
        dto.setTipo(x.getTipo());
        dto.setMensaje(x.getMensaje());
        dto.setFecha(x.getFecha());
        dto.setLeida(x.getLeida());
        dto.setIdEvento(x.getIdEvento());
        return dto;
    }
}
