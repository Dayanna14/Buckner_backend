package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.MenuMensualInsertDTO;
import pe.edu.upc.buckner_backend.dtos.MenuMensualListDTO;
import pe.edu.upc.buckner_backend.entities.MenuMensual;
import pe.edu.upc.buckner_backend.servicesinterfaces.IMenuMensualService;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/api/menus")
public class MenuMensualController {
    private final IMenuMensualService service;
    private final ModelMapper modelMapper;

    public MenuMensualController(IMenuMensualService service, ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    // ===== CRUD =====

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<MenuMensualListDTO> listar() {
        return service.list().stream()
                .map(x -> modelMapper.map(x, MenuMensualListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public MenuMensualListDTO listarId(@PathVariable int id) {
        return modelMapper.map(service.listId(id), MenuMensualListDTO.class);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public ResponseEntity<MenuMensualListDTO> insertar(@Valid @RequestBody MenuMensualInsertDTO dto) {
        MenuMensual menuMensual = modelMapper.map(dto, MenuMensual.class);
        MenuMensual guardado = service.insert(menuMensual);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(modelMapper.map(guardado, MenuMensualListDTO.class));
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public MenuMensualListDTO modificar(@Valid @RequestBody MenuMensualInsertDTO dto) {
        MenuMensual menuMensual = modelMapper.map(dto, MenuMensual.class);
        return modelMapper.map(service.update(menuMensual), MenuMensualListDTO.class);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ===== Consultas propias =====

    @GetMapping("/mes")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public MenuMensualListDTO buscarPorMes(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate mes) {
        return modelMapper.map(service.buscarPorMes(mes), MenuMensualListDTO.class);
    }
}
