package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.EntregaLimpiezaInsertDTO;
import pe.edu.upc.buckner_backend.dtos.EntregaLimpiezaListDTO;
import pe.edu.upc.buckner_backend.entities.EntregaLimpieza;
import pe.edu.upc.buckner_backend.servicesinterfaces.IEntregaLimpiezaService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/entregas-limpieza")
public class EntregaLimpiezaController {
    private final IEntregaLimpiezaService service;
    private final ModelMapper modelMapper;

    public EntregaLimpiezaController(IEntregaLimpiezaService service, ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    // ===== CRUD =====

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<EntregaLimpiezaListDTO> listar() {
        return service.list().stream()
                .map(x -> modelMapper.map(x, EntregaLimpiezaListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public EntregaLimpiezaListDTO listarId(@PathVariable int id) {
        return modelMapper.map(service.listId(id), EntregaLimpiezaListDTO.class);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public ResponseEntity<EntregaLimpiezaListDTO> insertar(@Valid @RequestBody EntregaLimpiezaInsertDTO dto) {
        EntregaLimpieza entregaLimpieza = modelMapper.map(dto, EntregaLimpieza.class);
        EntregaLimpieza guardado = service.insert(entregaLimpieza);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(modelMapper.map(guardado, EntregaLimpiezaListDTO.class));
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public EntregaLimpiezaListDTO modificar(@Valid @RequestBody EntregaLimpiezaInsertDTO dto) {
        EntregaLimpieza entregaLimpieza = modelMapper.map(dto, EntregaLimpieza.class);
        return modelMapper.map(service.update(entregaLimpieza), EntregaLimpiezaListDTO.class);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ===== Consultas propias =====

    @GetMapping("/por-revisar/{idReceptora}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<EntregaLimpiezaListDTO> porRevisar(@PathVariable Long idReceptora) {
        return service.porRevisar(idReceptora).stream()
                .map(x -> modelMapper.map(x, EntregaLimpiezaListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/turno/{idTurno}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<EntregaLimpiezaListDTO> historialDeTurno(@PathVariable int idTurno) {
        return service.historialDeTurno(idTurno).stream()
                .map(x -> modelMapper.map(x, EntregaLimpiezaListDTO.class))
                .collect(Collectors.toList());
    }
}
