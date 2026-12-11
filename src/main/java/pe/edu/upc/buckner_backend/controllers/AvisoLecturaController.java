package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.AvisoLecturaInsertDTO;
import pe.edu.upc.buckner_backend.dtos.AvisoLecturaListDTO;
import pe.edu.upc.buckner_backend.entities.AvisoLectura;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAvisoLecturaService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/lecturas")
public class AvisoLecturaController {
    private final IAvisoLecturaService service;
    private final ModelMapper modelMapper;

    public AvisoLecturaController(IAvisoLecturaService service, ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    // ===== CRUD =====

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<AvisoLecturaListDTO> listar() {
        return service.list().stream()
                .map(x -> modelMapper.map(x, AvisoLecturaListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public AvisoLecturaListDTO listarId(@PathVariable int id) {
        return modelMapper.map(service.listId(id), AvisoLecturaListDTO.class);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public ResponseEntity<AvisoLecturaListDTO> insertar(@Valid @RequestBody AvisoLecturaInsertDTO dto) {
        AvisoLectura avisoLectura = modelMapper.map(dto, AvisoLectura.class);
        AvisoLectura guardado = service.insert(avisoLectura);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(modelMapper.map(guardado, AvisoLecturaListDTO.class));
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public AvisoLecturaListDTO modificar(@Valid @RequestBody AvisoLecturaInsertDTO dto) {
        AvisoLectura avisoLectura = modelMapper.map(dto, AvisoLectura.class);
        return modelMapper.map(service.update(avisoLectura), AvisoLecturaListDTO.class);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ===== Consultas propias =====

    @GetMapping("/contar/{idAviso}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public long contarLecturas(@PathVariable int idAviso) {
        return service.contarLecturas(idAviso);
    }

    @GetMapping("/ya-leyo")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public boolean yaLeyo(@RequestParam int idAviso, @RequestParam Long idUsuario) {
        return service.yaLeyo(idAviso, idUsuario);
    }
}
