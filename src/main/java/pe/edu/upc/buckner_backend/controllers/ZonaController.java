package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.ZonaDTOInsert;
import pe.edu.upc.buckner_backend.dtos.ZonaDTOList;
import pe.edu.upc.buckner_backend.entities.Zona;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IZonaService;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/zonas")
public class ZonaController {
    private final ModelMapper modelMapper;
    private final IZonaService zS;

    public ZonaController(ModelMapper modelMapper, IZonaService zS) {
        this.modelMapper = modelMapper;
        this.zS = zS;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<ZonaDTOList>> listar() {
        List<ZonaDTOList> lista = zS.list()
                .stream()
                .map(zona -> modelMapper.map(zona, ZonaDTOList.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<ZonaDTOInsert> buscarId(@PathVariable Long id) {
        Zona zona = zS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe la zona con el id: " + id
                ));
        ZonaDTOInsert responseDTO = modelMapper.map(zona, ZonaDTOInsert.class);
        return ResponseEntity.ok(responseDTO);
    }

    @PostMapping
    public ResponseEntity<ZonaDTOInsert> registrar(@Valid @RequestBody ZonaDTOInsert dto) {
        Zona zona = modelMapper.map(dto, Zona.class);
        zona.setIdZona(null); // el front envía id 0 al registrar
        zS.insert(zona);

        ZonaDTOInsert responseDTO = modelMapper.map(zona, ZonaDTOInsert.class);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(zona.getIdZona())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    @PutMapping
    public ResponseEntity<ZonaDTOInsert> actualizar(@Valid @RequestBody ZonaDTOInsert dto) {
        Zona existente = zS.listId(dto.getIdZona())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe la zona con el id: " + dto.getIdZona()
                ));

        Zona zona = modelMapper.map(dto, Zona.class);
        zona.setIdZona(existente.getIdZona());
        zS.update(zona);

        ZonaDTOInsert responseDTO = modelMapper.map(zona, ZonaDTOInsert.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Zona zona = zS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe la zona con el id: " + id
                ));
        // Desactivación lógica (tabla 7.15): la zona se conserva para el historial de turnos
        zona.setActiva(false);
        zS.update(zona);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/activas")
    public ResponseEntity<List<ZonaDTOList>> listarActivas() {
        List<ZonaDTOList> lista = zS.listarActivas()
                .stream()
                .map(zona -> modelMapper.map(zona, ZonaDTOList.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/frecuencia")
    public ResponseEntity<List<ZonaDTOList>> obtenerPorFrecuencia(@RequestParam String frecuencia) {
        List<ZonaDTOList> lista = zS.obtenerPorFrecuencia(frecuencia)
                .stream()
                .map(zona -> modelMapper.map(zona, ZonaDTOList.class))
                .toList();

        return ResponseEntity.ok(lista);
    }
}
