package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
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
    private final ModelMapper modelMapper;
    private final ICategoriaGastoService cgS;

    public CategoriaGastoController(ICategoriaGastoService cgS, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.cgS = cgS;
    }

    @PostMapping
    public ResponseEntity<CategoriaGastoDTO> registrar(@Valid @RequestBody CategoriaGastoDTO dto) {
        if (cgS.existe(dto.getNombre())) {
            throw new BusinessException("Ya existe una categoría con ese nombre.");
        }

        CategoriaGasto x = modelMapper.map(dto, CategoriaGasto.class);
        x.setIdCategoria(null); // el front envía id 0 al registrar
        if (x.getActiva() == null) {
            x.setActiva(true);
        }

        cgS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdCategoria())
                .toUri();

        CategoriaGastoDTO responseDTO = modelMapper.map(x, CategoriaGastoDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<CategoriaGastoDTO>> listar() {
        List<CategoriaGastoDTO> lista = cgS.list()
                .stream()
                .map(categoriaGasto -> modelMapper.map(categoriaGasto, CategoriaGastoDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaGastoDTO> buscarId(@PathVariable Long id) {
        CategoriaGasto x = cgS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La categoría de gasto no existe."));
        CategoriaGastoDTO responseDTO = modelMapper.map(x, CategoriaGastoDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    // Quien sube un comprobante elige el grupo
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/activas")
    public ResponseEntity<List<CategoriaGastoDTO>> listarActivas() {
        List<CategoriaGastoDTO> lista = cgS.listarActivas()
                .stream()
                .map(categoriaGasto -> modelMapper.map(categoriaGasto, CategoriaGastoDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<CategoriaGastoDTO> actualizar(@Valid @RequestBody CategoriaGastoDTO dto) {
        CategoriaGasto existente = cgS.listId(dto.getIdCategoria())
                .orElseThrow(() -> new ResourceNotFoundException("La categoría de gasto con id " + dto.getIdCategoria() + " no existe."));

        existente.setNombre(dto.getNombre());
        existente.setCodigo(dto.getCodigo());
        existente.setOrden(dto.getOrden());
        existente.setActiva(dto.getActiva());
        if (existente.getActiva() == null) {
            existente.setActiva(true);
        }

        cgS.update(existente);
        CategoriaGastoDTO responseDTO = modelMapper.map(existente, CategoriaGastoDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        CategoriaGasto x = cgS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La categoría de gasto no existe."));
        // Desactivación lógica: la categoría se conserva para los gastos ya registrados
        x.setActiva(false);
        cgS.update(x);
        return ResponseEntity.noContent().build();
    }
}
