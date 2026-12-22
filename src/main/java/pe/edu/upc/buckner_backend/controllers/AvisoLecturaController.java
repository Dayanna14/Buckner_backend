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
import pe.edu.upc.buckner_backend.servicesinterfaces.IAvisoLecturaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAvisoService;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/avisos-lectura")
public class AvisoLecturaController {
    private final ModelMapper modelMapper;
    private final IAvisoLecturaService alS;
    private final IAvisoService aS;
    private final IUsersService uS;

    public AvisoLecturaController(IAvisoLecturaService alS, IAvisoService aS, IUsersService uS, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.alS = alS;
        this.aS = aS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<AvisoLecturaDTO> registrar(@Valid @RequestBody AvisoLecturaDTO dto) {
        Aviso aviso = aS.listId(dto.getIdAviso())
                .orElseThrow(() -> new ResourceNotFoundException("El aviso no existe!!."));
        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("El usuario no existe!!."));

        AvisoLectura al = modelMapper.map(dto, AvisoLectura.class);
        al.setIdLectura(null); // el front envía id 0 al registrar
        al.setFechaLectura(dto.getFechaLectura() != null ? dto.getFechaLectura() : LocalDateTime.now());
        al.setAviso(aviso);
        al.setUsuario(usuario);

        alS.insert(al);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(al.getIdLectura())
                .toUri();

        AvisoLecturaDTO responseDTO = modelMapper.map(al, AvisoLecturaDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<AvisoLecturaDTO>> listar() {
        List<AvisoLecturaDTO> lista = alS.list()
                .stream()
                .map(avisoLectura -> modelMapper.map(avisoLectura, AvisoLecturaDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/aviso/{idAviso}")
    public ResponseEntity<List<AvisoLecturaDTO>> listarPorAviso(@PathVariable Long idAviso) {
        List<AvisoLecturaDTO> lista = alS.listarPorAviso(idAviso)
                .stream()
                .map(avisoLectura -> modelMapper.map(avisoLectura, AvisoLecturaDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<AvisoLecturaDTO>> listarPorUsuario(@PathVariable Long idUsuario) {
        List<AvisoLecturaDTO> lista = alS.listarPorUsuario(idUsuario)
                .stream()
                .map(avisoLectura -> modelMapper.map(avisoLectura, AvisoLecturaDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<AvisoLecturaDTO> actualizar(@Valid @RequestBody AvisoLecturaDTO dto) {
        AvisoLectura existente = alS.listId(dto.getIdLectura())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un registro de lectura con el id: " + dto.getIdLectura()));
        Aviso aviso = aS.listId(dto.getIdAviso())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un aviso con el id: " + dto.getIdAviso()));
        Users usuario = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un usuario con el id: " + dto.getIdUsuario()));

        if (dto.getFechaLectura() != null) {
            existente.setFechaLectura(dto.getFechaLectura());
        }
        existente.setAviso(aviso);
        existente.setUsuario(usuario);

        alS.update(existente);

        AvisoLecturaDTO responseDTO = modelMapper.map(existente, AvisoLecturaDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        AvisoLectura existente = alS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El registro de lectura no existe!!."));
        alS.delete(existente.getIdLectura());
        return ResponseEntity.noContent().build();
    }
}
