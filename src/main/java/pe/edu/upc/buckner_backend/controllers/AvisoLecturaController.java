package pe.edu.upc.buckner_backend.controllers;

import java.time.LocalDateTime;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.AvisoLecturaDTO;
import pe.edu.upc.buckner_backend.entities.Aviso;
import pe.edu.upc.buckner_backend.entities.AvisoLectura;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IUsersRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAvisoLecturaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAvisoService;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/avisos-lectura")
public class AvisoLecturaController {
    private final IAvisoLecturaService alS;
    private final IAvisoService aS;
    private final IUsersRepository uR;

    public AvisoLecturaController(IAvisoLecturaService alS, IAvisoService aS, IUsersRepository uR) {
        this.alS = alS;
        this.aS = aS;
        this.uR = uR;
    }

    @PostMapping
    public ResponseEntity<AvisoLecturaDTO> registrar(@Valid @RequestBody AvisoLecturaDTO dto) {
        Aviso aviso = aS.listId(dto.getIdAviso())
                .orElseThrow(() -> new ResourceNotFoundException("El aviso no existe!!."));
        Users usuario = uR.findById(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("El usuario no existe!!."));

        AvisoLectura al = new AvisoLectura();
        al.setFechaLectura(dto.getFechaLectura() != null ? dto.getFechaLectura() : LocalDateTime.now());
        al.setAviso(aviso);
        al.setUsuario(usuario);

        alS.insert(al);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(al.getIdLectura())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(al));
    }

    @GetMapping
    public ResponseEntity<List<AvisoLecturaDTO>> listar() {
        List<AvisoLecturaDTO> lista = alS.list()
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/aviso/{idAviso}")
    public ResponseEntity<List<AvisoLecturaDTO>> listarPorAviso(@PathVariable Long idAviso) {
        List<AvisoLecturaDTO> lista = alS.listarPorAviso(idAviso)
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<AvisoLecturaDTO>> listarPorUsuario(@PathVariable Long idUsuario) {
        List<AvisoLecturaDTO> lista = alS.listarPorUsuario(idUsuario)
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<AvisoLecturaDTO> actualizar(@Valid @RequestBody AvisoLecturaDTO dto) {
        AvisoLectura existente = alS.listId(dto.getIdLectura())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un registro de lectura con el id: " + dto.getIdLectura()));
        Aviso aviso = aS.listId(dto.getIdAviso())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un aviso con el id: " + dto.getIdAviso()));
        Users usuario = uR.findById(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un usuario con el id: " + dto.getIdUsuario()));

        if (dto.getFechaLectura() != null) {
            existente.setFechaLectura(dto.getFechaLectura());
        }
        existente.setAviso(aviso);
        existente.setUsuario(usuario);

        alS.update(existente);

        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        AvisoLectura existente = alS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El registro de lectura no existe!!."));
        alS.delete(existente.getIdLectura());
        return ResponseEntity.noContent().build();
    }

    private AvisoLecturaDTO mapToDTO(AvisoLectura al) {
        AvisoLecturaDTO dto = new AvisoLecturaDTO();
        dto.setIdLectura(al.getIdLectura());
        dto.setFechaLectura(al.getFechaLectura());
        dto.setIdAviso(al.getAviso().getIdAviso());
        dto.setIdUsuario(al.getUsuario().getId());
        dto.setTituloAviso(al.getAviso().getTitulo());
        dto.setApodoUsuario(al.getUsuario().getApodo());
        return dto;
    }
}
