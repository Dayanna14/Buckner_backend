package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDateTime;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.AvisoDTO;
import pe.edu.upc.buckner_backend.entities.Aviso;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAvisoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
@RequestMapping("/api/avisos")
public class AvisoController {
    private final ModelMapper modelMapper;
    private final IAvisoService aS;
    private final IUsersService uS;

    public AvisoController(IAvisoService aS, IUsersService uS, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.aS = aS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<AvisoDTO> registrar(@Valid @RequestBody AvisoDTO dto) {
        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("El usuario no existe!!."));

        Aviso aviso = modelMapper.map(dto, Aviso.class);
        aviso.setIdAviso(null); // el front envía id 0 al registrar
        aviso.setFechaPublicacion(dto.getFechaPublicacion() != null ? dto.getFechaPublicacion() : LocalDateTime.now());
        aviso.setUsuario(usuario);

        aS.insert(aviso);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(aviso.getIdAviso())
                .toUri();

        AvisoDTO responseDTO = modelMapper.map(aviso, AvisoDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<AvisoDTO>> listar() {
        List<AvisoDTO> lista = aS.list()
                .stream()
                .map(aviso -> modelMapper.map(aviso, AvisoDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/activos")
    public ResponseEntity<List<AvisoDTO>> listarActivos() {
        List<AvisoDTO> lista = aS.listarActivos()
                .stream()
                .map(aviso -> modelMapper.map(aviso, AvisoDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/tipo")
    public ResponseEntity<List<AvisoDTO>> listarPorTipo(@RequestParam String tipo) {
        List<AvisoDTO> lista = aS.listarPorTipo(tipo)
                .stream()
                .map(aviso -> modelMapper.map(aviso, AvisoDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<AvisoDTO> actualizar(@Valid @RequestBody AvisoDTO dto) {
        Aviso existente = aS.listId(dto.getIdAviso())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un aviso con el id: " + dto.getIdAviso()));

        Users usuario = uS.listId(dto.getIdUsuario())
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

        AvisoDTO responseDTO = modelMapper.map(existente, AvisoDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Aviso existente = aS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El aviso no existe!!."));
        // Retiro controlado (tabla 7.15): el aviso deja de estar vigente, pero se conserva con sus lecturas
        existente.setActivo(false);
        aS.update(existente);
        return ResponseEntity.noContent().build();
    }
}
