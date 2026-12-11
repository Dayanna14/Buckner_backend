package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.IngredientePlatoInsertDTO;
import pe.edu.upc.buckner_backend.dtos.IngredientePlatoListDTO;
import pe.edu.upc.buckner_backend.entities.IngredientePlato;
import pe.edu.upc.buckner_backend.servicesinterfaces.IIngredientePlatoService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ingredientes")
public class IngredientePlatoController {
    private final IIngredientePlatoService service;
    private final ModelMapper modelMapper;

    public IngredientePlatoController(IIngredientePlatoService service, ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    // ===== CRUD =====

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<IngredientePlatoListDTO> listar() {
        return service.list().stream()
                .map(x -> modelMapper.map(x, IngredientePlatoListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public IngredientePlatoListDTO listarId(@PathVariable int id) {
        return modelMapper.map(service.listId(id), IngredientePlatoListDTO.class);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public ResponseEntity<IngredientePlatoListDTO> insertar(@Valid @RequestBody IngredientePlatoInsertDTO dto) {
        IngredientePlato ingredientePlato = modelMapper.map(dto, IngredientePlato.class);
        IngredientePlato guardado = service.insert(ingredientePlato);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(modelMapper.map(guardado, IngredientePlatoListDTO.class));
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public IngredientePlatoListDTO modificar(@Valid @RequestBody IngredientePlatoInsertDTO dto) {
        IngredientePlato ingredientePlato = modelMapper.map(dto, IngredientePlato.class);
        return modelMapper.map(service.update(ingredientePlato), IngredientePlatoListDTO.class);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ===== Consultas propias =====

    @GetMapping("/plato/{idPlato}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<IngredientePlatoListDTO> recetaDePlato(@PathVariable int idPlato) {
        return service.recetaDePlato(idPlato).stream()
                .map(x -> modelMapper.map(x, IngredientePlatoListDTO.class))
                .collect(Collectors.toList());
    }
}
