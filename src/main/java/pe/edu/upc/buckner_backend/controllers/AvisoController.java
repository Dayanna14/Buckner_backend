package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.AvisoInsertDTO;
import pe.edu.upc.buckner_backend.dtos.AvisoListDTO;
import pe.edu.upc.buckner_backend.entities.Aviso;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAvisoService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/avisos")
public class AvisoController {
    private final IAvisoService service;
    private final ModelMapper modelMapper;

    public AvisoController(IAvisoService service, ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    // ===== CRUD =====

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<AvisoListDTO> listar() {
        return service.list().stream()
                .map(x -> modelMapper.map(x, AvisoListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public AvisoListDTO listarId(@PathVariable int id) {
        return modelMapper.map(service.listId(id), AvisoListDTO.class);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public ResponseEntity<AvisoListDTO> insertar(@Valid @RequestBody AvisoInsertDTO dto) {
        Aviso aviso = modelMapper.map(dto, Aviso.class);
        Aviso guardado = service.insert(aviso);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(modelMapper.map(guardado, AvisoListDTO.class));
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public AvisoListDTO modificar(@Valid @RequestBody AvisoInsertDTO dto) {
        Aviso aviso = modelMapper.map(dto, Aviso.class);
        return modelMapper.map(service.update(aviso), AvisoListDTO.class);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ===== Consultas propias =====

    @GetMapping("/recientes")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<AvisoListDTO> listarRecientes() {
        return service.listarRecientes().stream()
                .map(x -> modelMapper.map(x, AvisoListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/no-leidos/{idUsuario}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<AvisoListDTO> noLeidos(@PathVariable Long idUsuario) {
        return service.noLeidos(idUsuario).stream()
                .map(x -> modelMapper.map(x, AvisoListDTO.class))
                .collect(Collectors.toList());
    }
}
