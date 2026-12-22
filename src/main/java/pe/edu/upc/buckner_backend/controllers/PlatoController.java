package pe.edu.upc.buckner_backend.controllers;

import pe.edu.upc.buckner_backend.exceptions.BusinessException;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.PlatoDTO;
import pe.edu.upc.buckner_backend.entities.Plato;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPlatoService;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
@RequestMapping("/api/platos")
public class PlatoController {
    private final ModelMapper modelMapper;
    private final IPlatoService plS;

    public PlatoController(ModelMapper modelMapper, IPlatoService plS) {
        this.modelMapper = modelMapper;
        this.plS = plS;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<PlatoDTO>> listar() {
        List<PlatoDTO> lista = plS.list()
                .stream()
                .map(pl -> modelMapper.map(pl, PlatoDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/activos")
    public ResponseEntity<List<PlatoDTO>> listarActivos() {
        List<PlatoDTO> lista = plS.listarActivos()
                .stream()
                .map(pl -> modelMapper.map(pl, PlatoDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<PlatoDTO> buscarId(@PathVariable Long id) {
        Plato plato = plS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el plato con el id: " + id));
        return ResponseEntity.ok(modelMapper.map(plato, PlatoDTO.class));
    }

    @PostMapping
    public ResponseEntity<PlatoDTO> registrar(@Valid @RequestBody PlatoDTO dto) {
        if (plS.existeNombre(dto.getNombre(), null)) {
            throw new BusinessException("Ya existe un plato con el nombre " + dto.getNombre() + ".");
        }
        Plato plato = modelMapper.map(dto, Plato.class);
        plato.setIdPlato(null); // el front envía id 0 al registrar
        plS.insert(plato);
        PlatoDTO responseDTO = modelMapper.map(plato, PlatoDTO.class);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(plato.getIdPlato())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    @PutMapping
    public ResponseEntity<PlatoDTO> actualizar(@Valid @RequestBody PlatoDTO dto) {
        if (plS.existeNombre(dto.getNombre(), dto.getIdPlato())) {
            throw new BusinessException("Ya existe un plato con el nombre " + dto.getNombre() + ".");
        }
        Plato existente = plS.listId(dto.getIdPlato())
                .orElseThrow(() -> new ResourceNotFoundException("No existe el plato con el id: " + dto.getIdPlato()));

        Plato plato = modelMapper.map(dto, Plato.class);
        plato.setIdPlato(existente.getIdPlato());
        plS.update(plato);

        return ResponseEntity.ok(modelMapper.map(plato, PlatoDTO.class));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Plato existente = plS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el plato con el id: " + id));
        // Desactivación lógica (tabla 7.15): el plato se conserva para el historial de menús
        existente.setActivo(false);
        plS.update(existente);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/proteina")
    public ResponseEntity<List<PlatoDTO>> obtenerPorProteina(@RequestParam String tipoProteina) {
        List<PlatoDTO> lista = plS.obtenerPorProteina(tipoProteina)
                .stream()
                .map(pl -> modelMapper.map(pl, PlatoDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }
}
