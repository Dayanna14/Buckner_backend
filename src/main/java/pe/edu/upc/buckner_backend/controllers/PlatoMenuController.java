package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.PlatoMenuInsertDTO;
import pe.edu.upc.buckner_backend.dtos.PlatoMenuListDTO;
import pe.edu.upc.buckner_backend.entities.PlatoMenu;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPlatoMenuService;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/api/platos-menu")
public class PlatoMenuController {
    private final IPlatoMenuService service;
    private final ModelMapper modelMapper;

    public PlatoMenuController(IPlatoMenuService service, ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    // ===== CRUD =====

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<PlatoMenuListDTO> listar() {
        return service.list().stream()
                .map(x -> modelMapper.map(x, PlatoMenuListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public PlatoMenuListDTO listarId(@PathVariable int id) {
        return modelMapper.map(service.listId(id), PlatoMenuListDTO.class);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public ResponseEntity<PlatoMenuListDTO> insertar(@Valid @RequestBody PlatoMenuInsertDTO dto) {
        PlatoMenu platoMenu = modelMapper.map(dto, PlatoMenu.class);
        PlatoMenu guardado = service.insert(platoMenu);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(modelMapper.map(guardado, PlatoMenuListDTO.class));
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public PlatoMenuListDTO modificar(@Valid @RequestBody PlatoMenuInsertDTO dto) {
        PlatoMenu platoMenu = modelMapper.map(dto, PlatoMenu.class);
        return modelMapper.map(service.update(platoMenu), PlatoMenuListDTO.class);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ===== Consultas propias =====

    @GetMapping("/menu/{idMenu}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<PlatoMenuListDTO> listarPorMenu(@PathVariable int idMenu) {
        return service.listarPorMenu(idMenu).stream()
                .map(x -> modelMapper.map(x, PlatoMenuListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/fecha")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<PlatoMenuListDTO> listarPorFecha(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return service.listarPorFecha(fecha).stream()
                .map(x -> modelMapper.map(x, PlatoMenuListDTO.class))
                .collect(Collectors.toList());
    }
}
