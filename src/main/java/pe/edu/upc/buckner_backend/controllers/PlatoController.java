package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.PlatoInsertDTO;
import pe.edu.upc.buckner_backend.dtos.PlatoListDTO;
import pe.edu.upc.buckner_backend.entities.Plato;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPlatoService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/platos")
public class PlatoController {
    private final IPlatoService service;
    private final ModelMapper modelMapper;

    public PlatoController(IPlatoService service, ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    // ===== CRUD =====

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<PlatoListDTO> listar() {
        return service.list().stream()
                .map(x -> modelMapper.map(x, PlatoListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public PlatoListDTO listarId(@PathVariable int id) {
        return modelMapper.map(service.listId(id), PlatoListDTO.class);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public ResponseEntity<PlatoListDTO> insertar(@Valid @RequestBody PlatoInsertDTO dto) {
        Plato plato = modelMapper.map(dto, Plato.class);
        Plato guardado = service.insert(plato);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(modelMapper.map(guardado, PlatoListDTO.class));
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public PlatoListDTO modificar(@Valid @RequestBody PlatoInsertDTO dto) {
        Plato plato = modelMapper.map(dto, Plato.class);
        return modelMapper.map(service.update(plato), PlatoListDTO.class);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ===== Consultas propias =====

    @GetMapping("/proteina/{tipoProteina}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<PlatoListDTO> listarPorProteina(@PathVariable String tipoProteina) {
        return service.listarPorProteina(tipoProteina).stream()
                .map(x -> modelMapper.map(x, PlatoListDTO.class))
                .collect(Collectors.toList());
    }
}
