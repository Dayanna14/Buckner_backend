package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.ZonaInsertDTO;
import pe.edu.upc.buckner_backend.dtos.ZonaListDTO;
import pe.edu.upc.buckner_backend.entities.Zona;
import pe.edu.upc.buckner_backend.servicesinterfaces.IZonaService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/zonas")
public class ZonaController {
    private final IZonaService service;
    private final ModelMapper modelMapper;

    public ZonaController(IZonaService service, ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    // ===== CRUD =====

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<ZonaListDTO> listar() {
        return service.list().stream()
                .map(x -> modelMapper.map(x, ZonaListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public ZonaListDTO listarId(@PathVariable int id) {
        return modelMapper.map(service.listId(id), ZonaListDTO.class);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ZonaListDTO> insertar(@Valid @RequestBody ZonaInsertDTO dto) {
        Zona zona = modelMapper.map(dto, Zona.class);
        Zona guardado = service.insert(zona);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(modelMapper.map(guardado, ZonaListDTO.class));
    }

    @PutMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ZonaListDTO modificar(@Valid @RequestBody ZonaInsertDTO dto) {
        Zona zona = modelMapper.map(dto, Zona.class);
        return modelMapper.map(service.update(zona), ZonaListDTO.class);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ===== Consultas propias =====

    @GetMapping("/activas")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<ZonaListDTO> listarActivas() {
        return service.listarActivas().stream()
                .map(x -> modelMapper.map(x, ZonaListDTO.class))
                .collect(Collectors.toList());
    }
}
