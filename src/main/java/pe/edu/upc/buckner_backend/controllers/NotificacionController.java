package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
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
    private final ModelMapper modelMapper;
    private final INotificacionService nS;
    private final IUsersService uS;

    public NotificacionController(INotificacionService nS, IUsersService uS, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.nS = nS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<NotificacionDTO> registrar(@Valid @RequestBody NotificacionDTO dto) {
        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdUsuario() + " no existe."));

        Notificacion x = modelMapper.map(dto, Notificacion.class);
        x.setIdNotificacion(null); // el front envía id 0 al registrar
        x.setUsuario(usuario);
        x.setTipo(dto.getTipo() == null ? null : dto.getTipo().toUpperCase());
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

        NotificacionDTO responseDTO = modelMapper.map(x, NotificacionDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<NotificacionDTO>> listar() {
        List<NotificacionDTO> lista = nS.list()
                .stream()
                .map(notificacion -> modelMapper.map(notificacion, NotificacionDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificacionDTO> buscarId(@PathVariable Long id) {
        Notificacion x = nS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La notificación no existe."));
        NotificacionDTO responseDTO = modelMapper.map(x, NotificacionDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/usuario/{idUsuario}/no-leidas")
    public ResponseEntity<List<NotificacionDTO>> listarNoLeidas(@PathVariable Long idUsuario) {
        List<NotificacionDTO> lista = nS.listarNoLeidas(idUsuario)
                .stream()
                .map(notificacion -> modelMapper.map(notificacion, NotificacionDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PutMapping("/{id}/leida")
    public ResponseEntity<NotificacionDTO> marcarLeida(@PathVariable Long id) {
        Notificacion x = nS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La notificación no existe."));
        x.setLeida(true);
        nS.update(x);
        NotificacionDTO responseDTO = modelMapper.map(x, NotificacionDTO.class);
        return ResponseEntity.ok(responseDTO);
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
        NotificacionDTO responseDTO = modelMapper.map(existente, NotificacionDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Notificacion x = nS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La notificación no existe."));
        nS.delete(x.getIdNotificacion());
        return ResponseEntity.noContent().build();
    }
}
