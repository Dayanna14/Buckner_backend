package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDateTime;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.AvisoDTO;
import pe.edu.upc.buckner_backend.entities.Aviso;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IUsersRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAvisoService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
@RequestMapping("/api/avisos")
public class AvisoController {
    private final IAvisoService aS;
    private final IUsersRepository uR;

    public AvisoController(IAvisoService aS, IUsersRepository uR) {
        this.aS = aS;
        this.uR = uR;
    }

    @PostMapping
    public ResponseEntity<AvisoDTO> registrar(@Valid @RequestBody AvisoDTO dto) {
        Users usuario = uR.findById(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("El usuario no existe!!."));

        Aviso aviso = new Aviso();
        aviso.setTitulo(dto.getTitulo());
        aviso.setMensaje(dto.getMensaje());
        aviso.setTipo(dto.getTipo());
        aviso.setFechaPublicacion(dto.getFechaPublicacion() != null ? dto.getFechaPublicacion() : LocalDateTime.now());
        aviso.setActivo(dto.getActivo());
        aviso.setUsuario(usuario);

        aS.insert(aviso);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(aviso.getIdAviso())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(aviso));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<AvisoDTO>> listar() {
        List<AvisoDTO> lista = aS.list()
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/activos")
    public ResponseEntity<List<AvisoDTO>> listarActivos() {
        List<AvisoDTO> lista = aS.listarActivos()
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/tipo")
    public ResponseEntity<List<AvisoDTO>> listarPorTipo(@RequestParam String tipo) {
        List<AvisoDTO> lista = aS.listarPorTipo(tipo)
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<AvisoDTO> actualizar(@Valid @RequestBody AvisoDTO dto) {
        Aviso existente = aS.listId(dto.getIdAviso())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un aviso con el id: " + dto.getIdAviso()));

        Users usuario = uR.findById(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un usuario con el id: " + dto.getIdUsuario()));

        existente.setTitulo(dto.getTitulo());
        existente.setMensaje(dto.getMensaje());
        existente.setTipo(dto.getTipo());
        if (dto.getFechaPublicacion() != null) {
            existente.setFechaPublicacion(dto.getFechaPublicacion());
        }
        existente.setActivo(dto.getActivo());
        existente.setUsuario(usuario);

        aS.update(existente);

        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Aviso existente = aS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El aviso no existe!!."));
        aS.delete(existente.getIdAviso());
        return ResponseEntity.noContent().build();
    }

    private AvisoDTO mapToDTO(Aviso aviso) {
        AvisoDTO dto = new AvisoDTO();
        dto.setIdAviso(aviso.getIdAviso());
        dto.setTitulo(aviso.getTitulo());
        dto.setMensaje(aviso.getMensaje());
        dto.setTipo(aviso.getTipo());
        dto.setFechaPublicacion(aviso.getFechaPublicacion());
        dto.setActivo(aviso.getActivo());
        dto.setIdUsuario(aviso.getUsuario().getId());
        dto.setApodoUsuario(aviso.getUsuario().getApodo());
        return dto;
    }
}