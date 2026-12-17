package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.CategoriaGastoDTO;
import pe.edu.upc.buckner_backend.entities.CategoriaGasto;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.ICategoriaGastoService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/categorias-gasto")
public class CategoriaGastoController {
    private final ICategoriaGastoService cgS;

    public CategoriaGastoController(ICategoriaGastoService cgS) {
        this.cgS = cgS;
    }

    @PostMapping
    public ResponseEntity<CategoriaGastoDTO> registrar(@Valid @RequestBody CategoriaGastoDTO dto) {
        if (cgS.existe(dto.getNombre())) {
            throw new BusinessException("Ya existe una categoría con ese nombre.");
        }

        CategoriaGasto x = new CategoriaGasto();
        x.setNombre(dto.getNombre());
        x.setActiva(dto.getActiva());
        if (x.getActiva() == null) {
            x.setActiva(true);
        }

        cgS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdCategoria())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @GetMapping
    public ResponseEntity<List<CategoriaGastoDTO>> listar() {
        return ResponseEntity.ok(cgS.list().stream().map(this::mapToDTO).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaGastoDTO> buscarId(@PathVariable Long id) {
        CategoriaGasto x = cgS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La categoría de gasto no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @GetMapping("/activas")
    public ResponseEntity<List<CategoriaGastoDTO>> listarActivas() {
        return ResponseEntity.ok(cgS.listarActivas().stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<CategoriaGastoDTO> actualizar(@Valid @RequestBody CategoriaGastoDTO dto) {
        CategoriaGasto existente = cgS.listId(dto.getIdCategoria())
                .orElseThrow(() -> new ResourceNotFoundException("La categoría de gasto con id " + dto.getIdCategoria() + " no existe."));

        existente.setNombre(dto.getNombre());
        existente.setActiva(dto.getActiva());
        if (existente.getActiva() == null) {
            existente.setActiva(true);
        }

        cgS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        CategoriaGasto x = cgS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La categoría de gasto no existe."));
        cgS.delete(x.getIdCategoria());
        return ResponseEntity.noContent().build();
    }

    private CategoriaGastoDTO mapToDTO(CategoriaGasto x) {
        CategoriaGastoDTO dto = new CategoriaGastoDTO();
        dto.setIdCategoria(x.getIdCategoria());
        dto.setNombre(x.getNombre());
        dto.setActiva(x.getActiva());
        return dto;
    }
}
