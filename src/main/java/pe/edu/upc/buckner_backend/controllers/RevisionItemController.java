package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.RevisionItemInsertDTO;
import pe.edu.upc.buckner_backend.dtos.RevisionItemListDTO;
import pe.edu.upc.buckner_backend.entities.RevisionItem;
import pe.edu.upc.buckner_backend.servicesinterfaces.IRevisionItemService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/revisiones")
public class RevisionItemController {
    private final IRevisionItemService service;
    private final ModelMapper modelMapper;

    public RevisionItemController(IRevisionItemService service, ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    // ===== CRUD =====

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<RevisionItemListDTO> listar() {
        return service.list().stream()
                .map(x -> modelMapper.map(x, RevisionItemListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public RevisionItemListDTO listarId(@PathVariable int id) {
        return modelMapper.map(service.listId(id), RevisionItemListDTO.class);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public ResponseEntity<RevisionItemListDTO> insertar(@Valid @RequestBody RevisionItemInsertDTO dto) {
        RevisionItem revisionItem = modelMapper.map(dto, RevisionItem.class);
        RevisionItem guardado = service.insert(revisionItem);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(modelMapper.map(guardado, RevisionItemListDTO.class));
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public RevisionItemListDTO modificar(@Valid @RequestBody RevisionItemInsertDTO dto) {
        RevisionItem revisionItem = modelMapper.map(dto, RevisionItem.class);
        return modelMapper.map(service.update(revisionItem), RevisionItemListDTO.class);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ===== Consultas propias =====

    @GetMapping("/entrega/{idEntrega}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public List<RevisionItemListDTO> listarPorEntrega(@PathVariable int idEntrega) {
        return service.listarPorEntrega(idEntrega).stream()
                .map(x -> modelMapper.map(x, RevisionItemListDTO.class))
                .collect(Collectors.toList());
    }
}
