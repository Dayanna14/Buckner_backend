package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.TurnoInsertDTO;
import pe.edu.upc.buckner_backend.dtos.TurnoListDTO;
import pe.edu.upc.buckner_backend.entities.Turno;
import pe.edu.upc.buckner_backend.servicesinterfaces.ITurnoService;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/api/turnos")
public class TurnoController {
    private final ITurnoService service;
    private final ModelMapper modelMapper;

    public TurnoController(ITurnoService service, ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    // ===== CRUD =====

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<TurnoListDTO> listar() {
        return service.list().stream()
                .map(x -> modelMapper.map(x, TurnoListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public TurnoListDTO listarId(@PathVariable int id) {
        return modelMapper.map(service.listId(id), TurnoListDTO.class);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public ResponseEntity<TurnoListDTO> insertar(@Valid @RequestBody TurnoInsertDTO dto) {
        Turno turno = modelMapper.map(dto, Turno.class);
        Turno guardado = service.insert(turno);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(modelMapper.map(guardado, TurnoListDTO.class));
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public TurnoListDTO modificar(@Valid @RequestBody TurnoInsertDTO dto) {
        Turno turno = modelMapper.map(dto, Turno.class);
        return modelMapper.map(service.update(turno), TurnoListDTO.class);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ===== Consultas propias =====

    @GetMapping("/mis-turnos/{idUsuario}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<TurnoListDTO> misTurnos(@PathVariable Long idUsuario) {
        return service.misTurnos(idUsuario, LocalDate.now()).stream()
                .map(x -> modelMapper.map(x, TurnoListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/dia")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<TurnoListDTO> turnosDelDia(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return service.turnosDelDia(fecha).stream()
                .map(x -> modelMapper.map(x, TurnoListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/buscar")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<TurnoListDTO> buscarPorTipoYRango(@RequestParam String tipo, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return service.listarPorTipoYRango(tipo, inicio, fin).stream()
                .map(x -> modelMapper.map(x, TurnoListDTO.class))
                .collect(Collectors.toList());
    }
}
